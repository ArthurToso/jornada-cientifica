# ADR-003 — Armazenamento de arquivos em filesystem local

- **Status:** aceito, com uma obrigação operacional (seção 5)
- **Data:** 2026-09-04
- **Contexto:** Fase 2 (RF20, RNF06). O aluno passa a entregar 3 ou mais PDFs de
  artigos de referência, até 50 MB cada. Antes disso o único arquivo do sistema era o
  anexo de orientação do professor.

---

## 1. Decisão

**Os arquivos continuam no filesystem local**, com o banco guardando apenas o caminho.
É o que o módulo `arquivo` já fazia desde a Fase 1; a Fase 2 confirma a escolha em vez
de trocá-la.

O fator que decidiu não foi desempenho nem tamanho: foi **o alvo de deploy**. Esta
aplicação roda na máquina de desenvolvimento e, se for hospedada, numa VM com volume
persistente — nunca numa PaaS de disco efêmero.

## 2. Alternativa descartada: `bytea` no Postgres

Guardar os bytes numa coluna `bytea` (ou, mais precisamente, numa tabela 1:1 separada,
para leitura de metadado não arrastar o PDF junto).

**O que ela resolveria, e é real:**

- Backup vira uma coisa só. `pg_dump` conteria o sistema inteiro.
- Gravar o arquivo passaria a ser transacional junto com a submissão. Hoje existe um
  caminho de erro codificado — `"Conteudo do arquivo nao esta mais disponivel no
  disco."`, em `ArquivoService.abrirConteudo` — que é a prova de que a inconsistência
  entre linha e arquivo é possível.
- Funcionaria em Render/Railway/Fly free tier, onde o disco é apagado a cada restart.

**Por que ainda assim não:**

- O deploy alvo tem disco persistente, então o benefício decisivo do `bytea` (sobreviver
  a disco efêmero) não se aplica.
- O download atual faz streaming com memória constante (`Files.newInputStream`). Com
  `bytea`, cada download carregaria o `byte[]` inteiro no heap da JVM — no teto da
  RNF06, 50 MB por download simultâneo.
- Free tier de Postgres costuma dar 1 GB de armazenamento, bem menos folga do que o
  disco de uma VM.
- Não custaria nada hoje, mas custaria retrabalho: o módulo `arquivo` já existe,
  funciona e está testado.

**O que teria sido preciso acertar, se um dia essa decisão for revista:** o mapeamento
correto é `@Column(columnDefinition = "bytea")` **sem `@Lob`**. Com `@Lob` e o driver
PostgreSQL, o Hibernate mapeia para `oid` (Large Object) em vez de `bytea`, o que
quebra leitura fora de transação e deixa objetos órfãos no banco.

## 3. O que a decisão obrigou a mudar

A escolha "filesystem" não é neutra: como o disco não é transacional, duas regras que
antes eram automáticas passaram a precisar de código explícito.

### 3.a. Origem do arquivo (`arq_arquivo.origem`, migration V10)

Anexo de orientação e produção de aluno têm regras **opostas**:

| | anexo de orientação | produção de aluno |
|---|---|---|
| quem baixa | qualquer autenticado | o autor e os professores |
| pode excluir | sim | **nunca** (regra 2) |

A informação de qual é qual fica gravada no próprio arquivo, no momento do upload.

**Por que não deduzir de quem referencia o arquivo.** A pergunta natural seria "este
arquivo está em alguma submissão?" — mas isso obrigaria o módulo `arquivo` a consultar
o módulo `submissao`, que já consulta `arquivo` através da `ArquivoFacade`. O grafo de
beans fecharia um ciclo (`ArquivoService → SubmissaoFacade → SubmissaoService →
ArquivoFacade → ArquivoService`) e o Spring recusaria subir a aplicação
(`allow-circular-references` é `false` por padrão desde o Boot 2.6). Quem faz o upload
já sabe a origem; guardá-la resolve as duas regras sem nenhuma dependência nova entre
módulos.

### 3.b. Autorização de download

`GET /api/arquivos/{id}` era `@PreAuthorize("isAuthenticated()")`. Estava correto
enquanto o único conteúdo era material de curso, público a todos os alunos por desenho.
A partir do momento em que o mesmo endpoint serve PDF de aluno, essa regra vira furo:
um aluno baixaria o material de outro apenas trocando o UUID da URL, contra a regra 6.

A regra passou para `Arquivo.podeSerBaixadoPor`. O "qualquer professor" é a mesma
simplificação já documentada em `VerificacaoVinculoProfessorAluno` — quando o módulo
`turma` existir, os dois apertam juntos para "professor das turmas deste aluno".

> **Fechado em 10/09/2026 (ADR-006).** O módulo `turma` existe, e os dois apertaram
> juntos. O segundo parâmetro de `Arquivo.podeSerBaixadoPor` deixou de ser
> `ehProfessor` e passou a ser `ehProfessorDoAutor`; quem resolve o vínculo é
> `ArquivoService`, consultando a `TurmaFacade` — entidade JPA não recebe injeção de
> dependência, então a decisão continua sendo função pura e a consulta sobe um nível.
> A direção `arquivo → turma` não reabre o ciclo da seção 3.a: `turma` depende só de
> `identidade`, e `TurmaSemDependenciasTest` falha se isso mudar.

## 4. Limitação conhecida e aceita

O upload acontece em duas etapas: o aluno sobe os PDFs um a um
(`POST /api/jornada/etapas/{id}/arquivos`) e só depois entrega
(`POST .../submissoes/arquivos`). Se ele desistir no meio, os arquivos já subidos ficam
órfãos em `arq_arquivo`, sem submissão que os referencie.

Não há faxina automática. A alternativa — mandar os três PDFs junto com a submissão numa
requisição só — obrigaria o servidor a bufferizar 150 MB de uma vez e faria um erro no
terceiro arquivo perder os três.

## 5. A contrapartida: o backup são duas coisas que só valem juntas

Esta é a consequência que a decisão cobra, e ela precisa estar escrita.

A regra 2 do CLAUDE.md diz que o histórico é permanente. Com os bytes fora do banco,
"permanente" vale exatamente o que valer **a pasta**, que nenhuma transação protege.

**Fazer backup do banco sem a pasta produz um histórico formalmente íntegro e
materialmente vazio:** todas as linhas de submissão continuam lá, todos os pareceres
continuam lá, e nenhum dos PDFs abre.

As duas coisas precisam ser tiradas juntas e restauradas juntas. Restaurar uma sem a
outra é perder o histórico, mesmo que o banco pareça completo.

### 5.a. O procedimento (JC0051)

Três scripts na raiz do repositório, em PowerShell (`.ps1`) e em shell (`.sh`):

| Script | O que faz |
|---|---|
| `backup` | Grava `backups/<AAAA-MM-DD_HHMMSS>/` com `banco.sql` (pg_dump), `arquivos.tar.gz` (a pasta) e `manifesto.txt` (instante, versão do schema, contagens, SHA-256 das duas peças e o resultado da verificação). O mesmo instante no nome é a identificação comum das duas peças. |
| `restaurar <pasta>` | Ordem: (1) confere as três peças e os hashes; (2) exige o backend parado; (3) pede para digitar `RESTAURAR`; (4) tira um backup de segurança do estado atual (`..._antes-de-restaurar`), se o banco existir; (5) recria o banco e carrega `banco.sql`; (6) troca a pasta pelo `arquivos.tar.gz`; (7) verifica. Banco antes da pasta: se o banco falhar, a pasta ainda não foi tocada. |
| `verificar-arquivos` | Compara cada ficha de `arq_arquivo` com o disco: **faltando** (ficha sem arquivo, defeito grave), **tamanho diferente** e **órfão** (arquivo sem ficha, só aviso). Roda sozinho e ao fim dos outros dois. |

```powershell
.\backup.ps1                                        # backend parado
.\restaurar.ps1 -Backup backups\2026-10-14_153000   # backend parado
.\verificar-arquivos.ps1
```

Decisões de 14/10/2026: o backup **recusa** rodar com algo na porta 8080
(`-MesmoComBackendLigado` força; com o backend no ar, um envio entre o dump e a cópia da
pasta descasa as duas peças); restaurar sempre tira o backup de segurança antes; nenhum
backup é apagado automaticamente. `backups/` está no `.gitignore`: é dado pessoal.

Um backup de versão antiga do schema pode ser restaurado: ao subir, o backend roda as
migrations que faltam.

**Caminho relativo (V46).** Até a V45, `arq_arquivo.caminho_armazenamento` guardava o
caminho absoluto (`D:\jornada-cientifica\backend\dados\arquivos\<uuid>`), e um backup só
restaurava na mesma pasta da mesma máquina. Desde a V46 a ficha guarda só o nome (o UUID)
e o `ArquivoService` monta o caminho com `jornada.arquivos.diretorio`. Testado: um backup
feito no Windows pelo `backup.ps1` foi restaurado pelo `restaurar.sh` com o mesmo
resultado.

**Testado em 14/10/2026** num banco descartável: backup, destruição do banco e da pasta,
restauração e download pela API de cada foto e anexo, com os mesmos bytes (SHA-256) e as
mesmas contagens de usuários, jornadas, submissões, pareceres e arquivos.

### 5.b. Limitações para a implantação

Ficam para quando houver servidor (a hospedagem ainda está em aberto com a orientação):

- **Agendamento.** Os scripts são manuais. No servidor, rodar o backup todo dia em
  horário sem uso (cron ou tarefa agendada), com o backend parado por alguns segundos ou
  com `--mesmo-com-backend-ligado` e atenção à verificação.
- **Cópia para fora da máquina.** Um backup no mesmo disco morre junto com ele. É preciso
  copiar `backups/` para outro lugar (outro disco, armazenamento em nuvem da instituição).
- **Retenção.** Hoje nada é apagado; no servidor, decidir quantos backups manter.
- **Disco que some no restart.** Em hospedagens gratuitas como Render, Railway ou Fly, o
  disco local é apagado a cada reinício: a pasta de arquivos sumiria sozinha. Nesses
  lugares é preciso um volume persistente, ou a migração para `bytea` (seção 6).
- **Mais de uma instância do backend.** Com duas máquinas servindo a API, cada uma teria
  a sua pasta. O filesystem local só vale com uma instância.

---

## 6. Consequências

- O módulo `arquivo` não mudou de forma; ganhou `origem` e a checagem de download.
- `spring.servlet.multipart.max-file-size` passou de 15 MB para 50 MB (RNF06);
  `max-request-size` ficou em 55 MB, e não em 150 MB, porque é um arquivo por
  requisição.
- Migrar para `bytea` no futuro continua possível: seria uma migration que lê os
  caminhos, carrega os bytes e grava na tabela nova. O ponto único de leitura
  (`ArquivoService.abrirConteudo`) é o que torna isso viável.

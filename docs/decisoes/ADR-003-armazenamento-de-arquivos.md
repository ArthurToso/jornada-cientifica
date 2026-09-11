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

Portanto, o backup do sistema é:

```bash
pg_dump -h localhost -p 5433 -U jornada jornada_cientifica > jornada.sql
tar -czf arquivos.tar.gz backend/dados/arquivos
```

As duas coisas precisam ser tiradas juntas e restauradas juntas. Restaurar uma sem a
outra é perder o histórico, mesmo que o banco pareça completo.

---

## 6. Consequências

- O módulo `arquivo` não mudou de forma; ganhou `origem` e a checagem de download.
- `spring.servlet.multipart.max-file-size` passou de 15 MB para 50 MB (RNF06);
  `max-request-size` ficou em 55 MB, e não em 150 MB, porque é um arquivo por
  requisição.
- Migrar para `bytea` no futuro continua possível: seria uma migration que lê os
  caminhos, carrega os bytes e grava na tabela nova. O ponto único de leitura
  (`ArquivoService.abrirConteudo`) é o que torna isso viável.

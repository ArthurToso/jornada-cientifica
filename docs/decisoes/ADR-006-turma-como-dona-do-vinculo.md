# ADR-006 — `turma` como dona do vínculo professor-aluno

- **Status:** aceito
- **Data:** 2026-09-10
- **Contexto:** a regra 6 da seção 2 do CLAUDE.md — "todo endpoint verifica o papel do
  usuário; professor só avalia alunos das turmas dele" — estava cumprida só na metade
  do papel. Não havia módulo `turma`, então "das turmas dele" não tinha como ser
  verificado, e quatro pontos do sistema simplificavam.

---

## 1. Os quatro pontos que simplificavam

Dois estavam documentados como simplificação consciente. Os outros dois só apareceram
quando fomos fechar os primeiros.

| Ponto | O que fazia | Onde estava escrito |
|---|---|---|
| `VerificacaoVinculoProfessorAluno` | `return true` | Javadoc da própria classe |
| `Arquivo.podeSerBaixadoPor` | qualquer professor baixa PDF de qualquer aluno | ADR-003 §3.b |
| `AvaliacaoService.listarPendentes` | fila com **todas** as etapas em análise do sistema | em lugar nenhum |
| `AvaliacaoService.obterDetalhe` | qualquer professor lê qualquer submissão pelo id na URL | em lugar nenhum |

Os dois últimos são o motivo de esta decisão existir como ADR e não como commit. Fechar
só os documentados deixaria a fila mostrando o nome do aluno e o título da etapa de
gente de outra turma — vazamento antes do 403, não depois.

## 2. Decisão

Um módulo `turma` novo, com duas tabelas (`trm_turma`, `trm_matricula`) e uma
`TurmaFacade` que expõe **exclusivamente respostas de vínculo**:

```java
boolean professorEnsinaAluno(UUID professorId, UUID alunoId);
List<UUID> listarAlunosDoProfessor(UUID professorId);
boolean alunoTemTurmaAtiva(UUID alunoId);
```

Nenhum DTO de turma atravessa a fronteira. Os outros módulos não precisam saber o nome
nem o código da turma — precisam saber se pode ou não.

> **Nota de 25/09/2026 (JC0083):** entrou um quarto método,
> `Optional<UUID> professorDoAluno(UUID alunoId)` — quem avalia este aluno hoje, para
> avisar o professor de uma entrega (RF80). É o inverso de `listarAlunosDoProfessor` e
> segue a mesma regra: resposta de vínculo, só com ids; nenhum nome ou código de turma
> sai. A direção da dependência não muda (`turma` continua importando só `identidade`),
> e quem o chama dentro de `submissao` é a mesma `VerificacaoVinculoProfessorAluno`
> (seção 3).

## 3. A direção da dependência, e por que não é o ciclo do ADR-003 §3.a

Três módulos passaram a chamar a `TurmaFacade`: `submissao`, `arquivo` e `jornada`.

O ADR-003 §3.a descreve um ciclo que o Spring recusaria
(`allow-circular-references = false` desde o Boot 2.6). Ele existia porque `arquivo`
iria perguntar a `submissao`, que **já perguntava a `arquivo`**:

```
ArquivoService → SubmissaoFacade → SubmissaoService → ArquivoFacade → ArquivoService
```

Aqui a direção é de mão única, porque `turma` depende só de `identidade`, e
`identidade` não depende de ninguém:

```
submissao ──> jornada ──> arquivo ──> turma ──> identidade
```

**A regra que preserva isso: `turma` nunca importa `arquivo`, `submissao`, `jornada`
ou `gamificacao`.** `TurmaSemDependenciasTest` lê os `import` dos `.java` do módulo e
falha se algum aparecer. É rústico de propósito — uma ferramenta de análise de
arquitetura resolveria o mesmo problema, mas seria uma dependência nova para uma regra
de três linhas.

### Entidade não chama Facade

`Arquivo` é entidade JPA e não recebe injeção de dependência, então a consulta ao
vínculo não cabe dentro de `podeSerBaixadoPor`. O parâmetro mudou de significado e
quem resolve é o service:

```java
// dominio/Arquivo.java — continua função pura, testável sem Spring
public boolean podeSerBaixadoPor(UUID usuarioId, boolean ehProfessorDoAutor)

// aplicacao/ArquivoService.java — aqui, sim, a Facade
boolean ehProfessorDoAutor = ehProfessor
        && turmaFacade.professorEnsinaAluno(usuarioId, arquivo.getEnviadoPor());
```

### Um único arquivo de `submissao` conhece `turma`

`VerificacaoVinculoProfessorAluno` continua sendo o ponto único da regra 6 dentro de
`submissao`, e ganhou um segundo método (`alunosQueEsteProfessorAvalia`) em vez de
`AvaliacaoService` chamar a `TurmaFacade` direto. A fila precisa filtrar uma lista
inteira, e perguntar um por um seria uma consulta por item.

## 4. Um aluno, uma turma ativa

**Decisão:** um aluno tem no máximo **uma** matrícula ATIVA; um professor tem quantas
turmas quiser.

O schema tem tabela de matrícula própria — o histórico de matrículas INATIVA é N — mas
com um índice único **parcial**:

```sql
CREATE UNIQUE INDEX uk_trm_matricula_aluno_ativa
    ON trm_matricula (aluno_id) WHERE estado = 'ATIVA';
```

**Alternativa descartada: aluno em N turmas.** É o caso realista (duas disciplinas), e
o schema o suportaria com `UNIQUE (turma_id, aluno_id)`. O que decidiu contra foi a
interação com "um aluno, uma jornada" (`jrn_jornada.aluno_id` é UNIQUE): com duas
turmas, dois professores veriam a **mesma** jornada na fila e qualquer um dos dois
poderia dar o parecer. Não há como dizer de quem é aquele trabalho. Uma turma ativa
por aluno dá um dono único à jornada e elimina a ambiguidade.

O custo, que é real: rematricular exige desmatricular antes. O serviço recusa com 409
dizendo em qual turma o aluno está, para o professor não bater na mensagem crua do
banco.

Índice único parcial é recurso de Postgres que o Hibernate não geraria — por isso nasce
escrito à mão na migration. `ddl-auto: validate` não valida índice, só tabela e coluna.

## 5. Sem turma não há jornada

**Decisão:** `JornadaService.obterOuIniciarJornada` exige matrícula ativa, para criar
**e** para obter. Sem ela, 409 com "Você ainda não está matriculado em uma turma.
Procure seu professor."

**Alternativa descartada: jornada livre, sem avaliador.** O aluno entraria, jogaria,
escreveria e submeteria; a submissão ficaria em `EM_ANALISE` e não apareceria na fila
de ninguém. Nada quebraria, e é justamente o problema: um beco sem saída silencioso,
em que o aluno escreve no vazio e descobre semanas depois. A turma é o contexto da
plataforma — é dela que sai o professor que avalia.

O alcance é maior do que parece. `obterOuIniciarJornada` é a porta de entrada de quase
tudo do lado do aluno, e todos estes passam a responder 409 para aluno sem turma:

- `GET /api/jornada` e `GET /api/jornada/fases/{id}` (via `TrilhaService`)
- os três POSTs de submissão e upload (via `SubmissaoController`)
- `GET /api/gamificacao/conquistas` (via `ConquistasService`)

**Consequência que precisa estar escrita:** o cadastro público de aluno continua
funcionando, mas o aluno recém-cadastrado não anda até um professor matriculá-lo. É
intencional. A tela que explica isso para ele está na seção 6.

### Desmatricular não apaga

Vai para `INATIVA`. Submissões e feedbacks não são tocados: são histórico permanente
(regra 2). O que o aluno perde é o acesso, e o professor deixa de vê-lo na fila.
Rematricular devolve tudo como estava — inclusive a data da primeira entrada na turma,
que `reativar()` não reescreve.

## 6. A dívida que esta decisão cobrou — paga em 10/09/2026

A regra da seção 5 era boa no backend e ruim na tela: o aluno sem turma via o erro
genérico do `erro-http-interceptor`, e não havia tela para o professor matricular
ninguém. Na prática, só os alunos das seeds entravam.

As três telas existem:

| Tela | Rota | O que faz |
|---|---|---|
| Turmas (professor) | `/professor/turmas` | criar, ver matriculados, matricular por e-mail, desmatricular |
| Minha turma (aluno) | `/aluno/turma` | a turma e quem a avalia, sem a lista de colegas (regra 6) |
| Sem turma | `/sem-turma` | a tradução do 409, com o e-mail que o aluno deve informar |

### O 409 virou contrato, não texto

`ConflitoDeEstadoException` ganhou um `codigo` opcional que o
`GlobalExceptionHandler` publica como propriedade do `ProblemDetail`, e
`jornada.aplicacao.AlunoSemTurmaException` o preenche com `ALUNO_SEM_TURMA`.

Foi preciso porque a tela precisa distinguir ESTE 409 dos outros do sistema (avaliar
versão superada, código de turma duplicado, aluno já matriculado em outra turma). A
alternativa era casar a string da mensagem — que é escrita para humanos e muda sem
aviso. Código é contrato; mensagem não.

### E o tratamento mora no interceptor

Pelo mesmo motivo do 401 que já estava lá: o 409 de sem-turma pode vir de qualquer
rota do aluno, porque todas passam por `obterOuIniciarJornada`. Tratar tela a tela
seria repetir a checagem em seis lugares e esquecer no sétimo.

### Uma consequência de layout que não é detalhe

`/sem-turma` fica **fora** do Shell do aluno. O Shell carrega trilha e conquistas ao
abrir, e as duas respondem 409 para quem está sem turma — dentro dele, a página
dispararia o mesmo erro que veio explicar, e o menu ficaria preso em "carregando XP…".
É rota de página inteira, como o login, ainda protegida por `exigePapel('ALUNO')`.

## 7. Os dados que já existiam

**Não houve migration de dados nem turma padrão em SQL.** O banco de demonstração é
descartável por construção — `reset-demo.ps1` faz `docker compose down -v` — e toda a
carga vem de seeds Java idempotentes. A turma entrou pelo mesmo caminho:

| Seed | Perfil | Order | Turma |
|---|---|---|---|
| `SeedTurmaLocal` | `local & !demo` | 5 | `professor@ufpr.br`, com aluno1 e aluno2 |
| `SeedDemoTurma` | `local & demo` | 15 | `profa@ufpr.br`, com aluno1, aluno2 e aluno3 |

São duas porque o professor que avalia muda conforme o perfil e o aluno só pode estar
em uma turma; o `!demo` evita que as duas briguem pelo índice único parcial.

Um `INSERT ... SELECT FROM idt_usuario` dentro de uma migration de `turma` acoplaria os
dois módulos no SQL — exatamente o que a seção 5 do CLAUDE.md proíbe no Java.

**O risco que sobra:** um banco `local` com alunos criados pelo cadastro público, fora
de aluno1/2/3. Esses ficam sem turma e batem no 409 até serem matriculados. O remédio
de um minuto é `.\reset-demo.ps1`.

---

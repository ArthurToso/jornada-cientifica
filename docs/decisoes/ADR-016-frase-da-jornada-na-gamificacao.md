# ADR-016 — Frase da jornada na gamificação

- **Status:** aceito
- **Data:** 2026-11-10
- **Issue:** JC0129 (#233) · **Requisito:** RF89
- **Completa:** ADR-005 (a `gamificacao` é dona das recompensas) e ADR-009 (recompensa por fase)

## Contexto

Na orientação de 09/11/2026 o professor pediu uma frase motivacional montada ao longo da
jornada. O professor cadastra um trecho em cada uma das 5 fases. O aluno ganha o trecho
de uma fase ao concluí-la e, no fim da jornada, vê a frase inteira. Exemplo: "Grandes /
ideias / merecem / ser / escritas.".

Decisões do usuário em 10/11/2026:
- o trecho pode ser uma palavra ou um trecho curto, com **até 40 caracteres**;
- é **igual para todos os alunos**, e **qualquer professor** pode alterá-lo;
- se o professor trocar o trecho depois que alunos já o ganharam, o aluno **vê sempre o
  texto atual**;
- fase concluída sem trecho cadastrado aparece como "concluída, sem palavra", e a frase
  final pula essa posição;
- o módulo dono é a `gamificacao`.

## Decisão

1. **Uma tabela só, `gam_trecho_da_frase`** (V50): `fase_id` (UNIQUE, sem foreign key,
   porque a fase é da `jornada`), `texto` e `atualizado_em`. Fase sem linha é fase sem
   trecho.
2. **"O aluno ganhou o trecho" = "o aluno já concluiu a fase alguma vez"**, e quem
   responde é o livro-razão de XP: existe crédito em `gam_credito_xp` com origem `FASE`
   para aquela fase. O `OuvinteDeFaseConcluida` grava esse crédito na primeira conclusão,
   mesmo com XP zero, e ele nunca é apagado. Duas regras saem disso sem código a mais:
   - reabrir uma etapa aprovada **não tira o trecho** (regra 3 do `CLAUDE.md`), como não
     tira o XP;
   - o aluno vê o texto atual, porque nada é copiado para ele.
3. **O aluno não recebe o que ainda falta.** `GET /api/gamificacao/frase` devolve as 5
   posições, mas o texto só vai nas fases conquistadas.
4. **Rotas do professor** em `/api/professor/frase`, sem dono por professor: qualquer
   professor lê e grava. A corrida de dois professores criando o trecho da mesma fase ao
   mesmo tempo é barrada pela UNIQUE e vira 409.

A `gamificacao` só lê a `jornada` pela `JornadaFacade` (fases e jornada do aluno), a
mesma dependência que já existia. Nenhuma dependência nova entre módulos.

## Alternativas descartadas

- **Tabela de concessão por aluno** (`gam_trecho_conquistado`, com cópia do texto): só se
  justificaria se o aluno ficasse com o texto antigo, e a decisão foi o contrário. Além
  disso, repetiria o que o livro-razão de XP já guarda.
- **Guardar o trecho na `jrn_fase`, no módulo `jornada`:** o trecho é uma recompensa, e
  recompensa é da `gamificacao` (ADR-005). A `jornada` teria de saber quem concluiu o
  quê para esconder o texto das fases que faltam, o que hoje só a `gamificacao` sabe.
- **Trecho por professor** (como os benefícios do ADR-009): o pedido foi de uma frase
  só para todos. Por professor exigiria resolver o professor do aluno e duplicar a frase.

## Consequências

- O XP e o trecho dependem do mesmo crédito. Se um dia o crédito de fase deixar de ser
  gravado (por exemplo, para fase sem bônus), a frase para de funcionar: o
  `FraseDaJornadaServiceTest` documenta essa dependência.
- O trecho pode ser trocado a qualquer momento, inclusive para quem já concluiu a jornada.
  Não há histórico das versões do trecho.
- No perfil local, o `SeedFraseLocal` preenche a frase de exemplo nas fases sem trecho.

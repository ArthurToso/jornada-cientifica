# ADR-009 — Benefícios como recompensa da `gamificacao`

- **Status:** aceito
- **Data:** 2026-09-28
- **Contexto:** JC0080 (RF76), primeira das três issues de benefícios pedidas na reunião
  de orientação de 21/09/2026 (JC0080 cadastro → JC0081 concessão → JC0082 uso). Até
  aqui, o que o aluno ganha ao concluir uma fase é só XP e emblema, concedidos
  automaticamente pela `gamificacao` (ADR-005). A orientação pediu um incentivo concreto
  da disciplina: o professor cadastra benefícios acadêmicos (ex.: ponto extra, uma
  orientação individual) que os alunos dele ganham ao concluir cada fase.

---

## 1. Decisão

**O benefício é um tipo novo de recompensa do módulo `gamificacao`, na tabela
`gam_beneficio`.** Pertence ao **professor** e vale para todos os alunos dele, em
qualquer turma. Cada benefício é de uma fase.

```
jornada ──publica──▶ FaseConcluidaEvent ──▶ gamificacao
                                            ├─ XP e emblema          (ADR-005)
                                            └─ benefícios do professor (JC0081)
```

A concessão (JC0081) escuta o mesmo `FaseConcluidaEvent` que já dá XP e emblema, e
guarda o que já concedeu do lado de quem concede — a mesma defesa contra evento repetido
do livro-razão de XP (ADR-005 §3).

## 2. O nome: Benefício, e não Recompensa

No glossário do CLAUDE.md, **Recompensa** já é "XP, emblema ou nível concedido ao
concluir etapa/fase". O benefício é uma recompensa, mas de outra natureza: é cadastrado
por uma pessoa, tem texto e anexo, e depois é **usado** (JC0082). Chamar a classe de
`Recompensa` faria o mesmo termo designar duas coisas no código. No código e na tela, é
**Benefício**.

## 3. Dependências novas da `gamificacao`

| Dependência | Para quê | Issue | Fecha ciclo? |
|---|---|---|---|
| `gamificacao → arquivo` | guardar o anexo opcional (ADR-003) | JC0080 | Não: `arquivo` só conhece `turma` |
| `gamificacao → jornada` | conferir que a fase existe (`JornadaFacade.existeFase`) | JC0080 | Não: a dependência já existia (ADR-005); `jornada` não conhece `gamificacao` |
| `gamificacao → turma` | achar o professor do aluno na concessão (`TurmaFacade.professorDoAluno`) e conferir que ele ainda ensina o aluno ao marcar o uso (`professorEnsinaAluno`) | JC0081, JC0082 | Não: `turma` só conhece `identidade` (ADR-006) |
| `gamificacao → identidade` | nome e e-mail de quem recebeu o benefício, na tela do professor (`IdentidadeFacade.obterUsuario`) | JC0082 | Não: `identidade` não importa nenhum módulo |

Nenhum módulo passa a importar a `gamificacao`: a seta continua num sentido só (ADR-005 §1).

**A fase.** `gam_beneficio.fase_id` guarda só o UUID da fase, sem foreign key para
`jrn_fase`, que é de outro módulo (CLAUDE.md §5). Ao cadastrar, a `gamificacao` pergunta
à `JornadaFacade` se a fase existe — uma resposta sim/não, sem DTO de fase. O nome da fase
na tela vem do `GET /api/professor/fases`, que a tela do professor já usa: o navegador
compõe as duas chamadas, como no ADR-005 §2.

## 4. O anexo: origem nova `ANEXO_BENEFICIO`

O módulo `arquivo` decide quem baixa e quem apaga pela **origem** gravada no upload
(migration V10). O anexo do benefício ganha origem própria, `ANEXO_BENEFICIO`, com as
regras do material do professor: qualquer usuário autenticado que tenha o id baixa, e o
professor pode excluir.

**Por que não restringir o download a quem ganhou o benefício.** A regra exigiria que o
`arquivo` consultasse a `gamificacao` — e a `gamificacao` já depende do `arquivo`. Seria um
ciclo, que o Spring recusa ao subir (ADR-003 §3.a). Na prática o id do anexo só chega ao
aluno que recebeu o benefício (JC0081); é a mesma proteção do anexo de orientação.

**Alternativa descartada:** reusar `ANEXO_ORIENTACAO`. As regras seriam as mesmas, mas a
origem gravada passaria a mentir sobre o que o arquivo é.

## 5. Ciclo de vida do benefício

- O professor cria, edita, **desativa e reativa** os próprios benefícios. Desativar para
  as concessões novas; reativar volta a valer para as concessões novas (decisão de
  28/09/2026). Quem já recebeu continua vendo o benefício (regra 2).
- Um benefício já concedido a alguém não pode mais ser editado, apagado nem ter o anexo
  trocado ou removido (409), só desativado — o aluno precisa continuar vendo exatamente o
  que ganhou (JC0081). Antes da primeira concessão, tudo é permitido.
- Apagar o benefício apaga também o anexo.
- Um professor não enxerga nem altera o benefício de outro: 403, como nas turmas (regra 6).

## 5a. A concessão: só na primeira conclusão da fase (JC0081)

O `FaseConcluidaEvent` sai de novo toda vez que o aluno reabre uma etapa e ela é
reaprovada (ADR-005 §3). O benefício, porém, **não é retroativo**: um benefício
cadastrado depois da primeira conclusão não pode ser pego reabrindo uma etapa.

Quem sabe se é a primeira conclusão é o **livro-razão de XP**: `ConcessaoDeXpService.creditar`
com origem `FASE` devolve `true` só quando o crédito da fase entra agora. O
`OuvinteDeFaseConcluida` credita o XP e, só nesse caso, chama a concessão dos benefícios. Os
dois participam da mesma transação (o `REQUIRES_NEW` do ouvinte): ou saem juntos, ou nenhum
sai.

A concessão entrega os benefícios **ativos** do professor da turma ativa do aluno naquele
momento (`TurmaFacade.professorDoAluno`); aluno sem turma não recebe nada. Mesmo assim ela
confere o que já deu, com `UNIQUE (beneficio_id, aluno_id)` em `gam_beneficio_concedido`: a
memória do que foi dado fica do lado de quem dá.

**Alternativa descartada:** uma tabela própria de "primeira conclusão da fase". Guardaria o
que o livro-razão já sabe. Só passaria a compensar se uma fase pudesse ser concluída sem
gerar crédito de XP.

**Consequência aceita:** quem concluiu uma fase antes da JC0081 já tem o crédito dela e não
recebe benefício dessa fase — coerente com "não retroativo".

## 5b. O uso do benefício, com histórico (JC0082)

O professor dono do benefício marca que o aluno já o usou, e pode desfazer uma marcação
errada — mas **o desfazer também fica registrado**. Por isso são duas coisas:

- `gam_beneficio_concedido.utilizado_em` / `marcado_por` guardam o **estado atual**, que é
  o que a tela de Conquistas lê numa consulta só;
- `gam_uso_de_beneficio` (V28) guarda **cada ação** (`MARCADO` ou `DESFEITO`, quem, quando),
  e nunca é apagada.

Só marca quem é dono do benefício **e** ainda ensina o aluno (`TurmaFacade.professorEnsinaAluno`):
o aluno que trocou de turma continua com o benefício, mas quem aplica é o professor atual
dele. As duas conferências respondem 403 (regra 6).

**Alternativa descartada:** só a tabela de histórico, derivando o estado da última ação.
Uma fonte só de verdade, mas toda leitura (Conquistas, tela do professor) passaria a buscar
a última linha de cada concessão.

## 5c. O resgate pelo WhatsApp (JC0088)

O professor liga, por benefício, o botão "Agendar pelo WhatsApp"
(`gam_beneficio.resgate_por_whatsapp`, V31). O **backend** monta o link "click to chat"
(`https://wa.me/<número>?text=<mensagem>`, classe `LinkWhatsapp`) e o entrega só no
benefício que o aluno ganhou (`BeneficioConquistadoDTO.linkWhatsapp`). O número nunca sai
em campo separado. O sistema só prepara a mensagem: quem clica em Enviar é o aluno, e
clicar não marca o uso (JC0082).

Decisões de 28/09/2026:
- **O link vai para o dono do benefício**, mesmo que o aluno tenha trocado de turma: é
  quem ofereceu e o único que pode marcar o uso (§5b).
- **A opção pode mudar sempre**, mesmo depois das concessões: ela muda só como o aluno
  combina o resgate, não o que ele ganhou. Por isso tem rota própria, fora do bloqueio de
  edição do §5.
- Ligar exige telefone cadastrado (JC0087). Se o professor tirar o número depois, o link
  vem nulo e a tela diz "Combine o resgate diretamente com seu professor".

A mensagem precisa do número e do nome da fase, e a `gamificacao` só guarda o `faseId`:
eles vêm de `JornadaFacade.obterResumoDaFase` (`FaseResumoDTO`), pela dependência
`gamificacao → jornada` que já existia.

**Armadilha registrada:** o `URLEncoder` do Java codifica para formulário HTML e troca o
espaço por `+`; num link `wa.me` isso chegaria como sinal de mais. `LinkWhatsapp` troca por
`%20`.

## 6. Alternativas descartadas

- **Módulo próprio `beneficio`.** Dividiria "o que o aluno ganha ao concluir a fase" em
  dois módulos que escutam o mesmo evento e respondem à mesma tela de Conquistas. A
  `gamificacao` já é, por definição, o lugar das recompensas.
- **Benefício por turma.** Decisão da orientação: o benefício é do professor e vale para
  todos os alunos dele. Por turma, o professor com duas turmas cadastraria tudo duas vezes.

## 7. Consequências

- Tabelas novas `gam_beneficio` (JC0080, V25), `gam_beneficio_concedido` (JC0081, V27) e
  `gam_uso_de_beneficio` (JC0082, V28); coluna `resgate_por_whatsapp` (JC0088, V31).
- `arq_arquivo.origem` aceita um valor novo (migration no CHECK).
- O aviso de benefício ganho (JC0085, V29) é o tipo `BENEFICIO_CONCEDIDO` da central de
  notificações, a partir do `BeneficioConcedidoEvent` que a `gamificacao` publica a cada
  concessão (ADR-010 §7).

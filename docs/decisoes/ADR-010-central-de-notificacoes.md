# ADR-010 — Central de notificações como módulo próprio, alimentado por eventos

- **Status:** aceito
- **Data:** 2026-09-25
- **Contexto:** JC0043 (RF79, RF29, RNF03), fatia base das notificações pedida na
  reunião de orientação de 21/09/2026. Até aqui a única notificação da plataforma era a
  de subida de nível (RF36), guardada pela `gamificacao` em `gam_notificacao_nivel` e
  mostrada só na tela de Conquistas. O aluno não era avisado de que o professor avaliou
  a entrega dele — e, desde a JC0089, a etapa seguinte só abre com essa avaliação.

---

## 1. Decisão

**As notificações ficam num módulo próprio, `notificacao`, dono da tabela
`ntf_notificacao`. Ele só escuta eventos de domínio de outros módulos, e nenhum módulo o
importa.** É o mesmo desenho da `gamificacao` (ADR-005).

```
submissao  ──publica──▶  SubmissaoAvaliadaEvent  ──▶  notificacao
                                                      (ntf_notificacao · sino)
```

O `submissao` não sabe que `notificacao` existe. Não há `NotificacaoFacade`: nenhum
módulo chama este, e uma Facade sem chamador seria abstração morta.

Cada notificação guarda destinatário, tipo, título, texto, link de destino, a origem
(o que a gerou), a data em que foi lida e a data de criação. Uma restrição
`UNIQUE (destinatario_id, tipo, origem_id)` impede que um evento repetido duplique o aviso.

## 2. O evento: `SubmissaoAvaliadaEvent`, em toda avaliação

O `submissao` passa a publicar `SubmissaoAvaliadaEvent` (em `submissao/api/evento/`,
porque outro módulo escuta — CLAUDE.md seção 5) em **toda** avaliação, aprovada ou com
revisão pedida. O evento leva o id do aluno, a etapa, o nome dela, a fase e a decisão.

O `SubmissaoAprovadaEvent` continua como está, só para o XP. Os dois não se fundem:
aquele só sai na **primeira** aprovação (a guarda do XP, regra 3), e o aluno precisa ser
avisado de toda avaliação, inclusive das reaprovações e dos pedidos de revisão.

## 3. Texto e link gravados na criação

O ouvinte monta o título, o texto e o link no momento em que o evento chega, e grava
tudo pronto. Abrir o sino é uma consulta a uma tabela só.

**Alternativa descartada: guardar só o tipo e os ids, e montar o texto na leitura.**
Abrir o sino — o que acontece a cada 60 segundos para cada usuário logado — chamaria as
Facades de `jornada` e `submissao` para descobrir nome de etapa e fase. E o texto mudaria
sozinho se a etapa fosse renomeada depois: a notificação deixaria de dizer o que
aconteceu. Gravada na criação, ela é um registro do momento, como o feedback.

## 4. Consulta periódica, e não tempo real

O frontend pergunta quantas notificações não lidas existem ao trocar de tela e a cada
60 segundos. A consulta usa o índice `(destinatario_id, lida_em)`.

**Alternativa descartada: WebSocket ou Server-Sent Events.** Exigiria conexão aberta por
usuário, reconexão, e outra configuração de segurança para autenticar a conexão. O que
se avisa é uma avaliação humana, que leva horas ou dias: 60 segundos de atraso não fazem
diferença para quem recebe.

## 5. Só dentro do sistema

**Alternativa descartada: e-mail.** Decisão da orientação. Além disso, e-mail exigiria
servidor de envio, tratamento de falha e o aluno em dia com o e-mail institucional.

## 6. Um módulo, e não um aviso por módulo

**Alternativa descartada: cada módulo guardar as próprias notificações**, como a
`gamificacao` já faz com `gam_notificacao_nivel`. O sino precisaria consultar N módulos
e juntar os resultados na ordem certa, e cada módulo reimplementaria "lida", contador e
paginação. A JC0086 migrou o aviso de subida de nível para a central (ver §7).

## 7. Consequências

- **Ouvinte após o commit.** O ouvinte usa `@TransactionalEventListener` (fase
  AFTER_COMMIT) com `REQUIRES_NEW`, pela mesma armadilha descrita no ADR-005 §4: sem a
  transação nova, nada do que ele grava persiste. Se gravar a notificação falhar, a
  avaliação do professor já está commitada e não volta atrás — o parecer é o fato que
  importa; o aviso é consequência.
- **Idempotência do lado de quem escuta.** O service confere a trinca (destinatário,
  tipo, origem) antes de gravar; a `UNIQUE` segura dois eventos iguais simultâneos.
- **Regra 6.** Todo endpoint tira o destinatário do token. A notificação de outro usuário
  responde 404, e não 403, para não confirmar que o id existe.
- **Sem FK entre módulos.** `destinatario_id` e `origem_id` não referenciam tabelas de
  outros módulos (CLAUDE.md seção 5).
- **Custo aceito.** O texto gravado não acompanha uma renomeação posterior. É o que se
  quer de um registro, e é o mesmo comportamento do feedback do professor.
- **Próximos tipos.** Matrícula (JC0084), benefício (JC0085) e subida de nível (JC0086)
  entram como tipos novos, cada um com a sua migration para o `CHECK` da coluna `tipo`.
- **Entrega recebida (JC0083, V21).** O `submissao` publica `SubmissaoRegistradaEvent` em
  toda submissão, já com o professor da turma ativa (`TurmaFacade.professorDoAluno`, nota
  no ADR-006 §2) e o nome do aluno. O ouvinte continua sem importar Facade: quem resolve
  é quem publica, como no `SubmissaoAvaliadaEvent`. Professor nulo (aluno sem turma)
  não gera aviso.
- **Matrícula realizada (JC0084, V22).** A `turma` publica `MatriculaRealizadaEvent` (em
  `turma/api/evento/`) a cada matrícula que fica ATIVA, nova ou reativada. Publicar não
  importa ninguém, então a `turma` continua dependendo só de `identidade` (ADR-006). A
  **origem do aviso é um `eventoId` gerado a cada matrícula**, e não o id da matrícula:
  rematricular na mesma turma reaproveita a linha de `trm_matricula`, e com o id dela a
  `UNIQUE (destinatario_id, tipo, origem_id)` barraria o aviso da rematrícula. O mesmo
  evento reentregue tem o mesmo `eventoId` e continua sem duplicar. Alternativa
  descartada: um contador de ativações em `trm_matricula`, que mexeria no esquema da
  `turma` só para servir a central.
- **Subida de nível (JC0086, V23 e V24).** A `gamificacao` deixou de guardar o aviso: a
  V24 apaga `gam_notificacao_nivel`, sem migrar as linhas antigas (aviso não é histórico
  acadêmico; banco de demonstração descartável, como no ADR-006 §7). O
  `ConcessaoDeXpService` publica `SubidaDeNivelEvent` (em `gamificacao/api/evento/`) por
  nível atravessado. Como a `gamificacao` só conhece o `jornadaId`, o `alunoId` do
  destinatário vem da nova `JornadaFacade.obterJornadaPorId` — a dependência
  `gamificacao → jornada` já existia (ADR-005). A origem do aviso é o id do nível
  (`gam_nivel.id`), o que mantém a regra da tabela antiga: um aviso por aluno por nível.
  O aviso sai depois do commit do crédito de XP, que por sua vez já roda depois do
  commit da aprovação. Alternativa descartada: pôr o `alunoId` no
  `SubmissaoAprovadaEvent` e no `FaseConcluidaEvent`, que mudaria o contrato de dois
  eventos e de quem os publica.
- **Benefício concedido (JC0085, V29).** A `ConcessaoDeBeneficioService` publica
  `BeneficioConcedidoEvent` (em `gamificacao/api/evento/`) a cada concessão gravada, com o
  título do benefício e o nome da fase prontos. A origem do aviso é o id da concessão: ela
  é única por aluno e benefício e nunca é recriada, então não precisa do `eventoId` da
  matrícula. Como o aviso de nível, sai depois do commit da transação que grava XP e
  benefícios juntos (ADR-009 §5a).

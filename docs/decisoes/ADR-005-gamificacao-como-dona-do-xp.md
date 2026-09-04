# ADR-005 — `gamificacao` como dona do XP, alimentada por eventos

- **Status:** aceito
- **Data:** 2026-09-04
- **Contexto:** entrada do módulo `gamificacao` (RF06, RF07, RF08, RF14, RF33, RF34,
  RF35, RF36). Até aqui o XP era somado dentro de `jornada`, numa coluna
  `jrn_jornada.xp_total`, no mesmo método que mudava o estado da etapa.

---

## 1. Decisão

**O XP passa a ser do módulo `gamificacao`, que o acumula reagindo a eventos de
domínio. `jrn_jornada.xp_total` foi derrubada (migration V13) e `jornada` não conta
mais XP.**

E, a regra que sustenta o módulo inteiro: **`gamificacao` não é importado por nenhum
outro módulo.** A seta aponta num sentido só.

```
submissao  ──publica──▶  SubmissaoAprovadaEvent  ──▶┐
jornada    ──publica──▶  FaseConcluidaEvent      ──▶┤
                                                    ▼
                                              gamificacao
                                    (XP · níveis · emblemas · notificação)
```

Nem `submissao` nem `jornada` sabem que `gamificacao` existe. Não há
`GamificacaoFacade`: uma Facade sem chamador seria abstração morta.

## 2. Por que o XP saiu de `jornada`

Enquanto XP era um número só, somado na aprovação de etapa, ficar em `jornada` era o
caminho mais curto — e estava certo para o que existia. O módulo `gamificacao` traz
três coisas que `jornada` não tem como responder sem virar outro módulo:

| | mora em | depende de |
|---|---|---|
| XP de conclusão de **etapa** | livro-razão | evento de `submissao` |
| XP de conclusão de **fase** | livro-razão | evento de `jornada` |
| nível, emblema, notificação | catálogo configurável | só do XP acumulado |

Manter `jrn_jornada.xp_total` **e** um total em `gamificacao` foi a alternativa mais
óbvia, e é a que foi descartada: os dois divergiriam já no primeiro dia, porque
`jornada` só creditava etapa e `gamificacao` credita etapa **e** fase. Dois números de
XP no sistema, sem regra dizendo qual manda — o mesmo defeito que a ADR-004 recusou ao
não guardar Delta e HTML em paralelo.

**Custo pago:** `TrilhaDTO` perdeu o `xpTotal`, e três telas (menu lateral, dashboard,
resultado da etapa) passaram a fazer uma segunda chamada, a
`GET /api/gamificacao/conquistas`. É essa composição no navegador que permite ao
backend manter `gamificacao` sem nenhum módulo importando-o.

A migration V13 reconstrói o livro-razão a partir de `jrn_progresso_etapa` antes de
derrubar a coluna — quem já tinha XP não perde XP.

## 3. O livro-razão, e por que ele é o coração do módulo

**Regra 3 da seção 2 do CLAUDE.md:** o aluno pode reabrir uma etapa já aprovada; ao
reenviar, a etapa volta para `EM_ANALISE` e precisa de nova aprovação. **O XP já
concedido não é removido — e também não pode ser concedido de novo.**

Cada crédito é uma linha em `gam_credito_xp`, com
`UNIQUE (jornada_id, origem, origem_id)`. Reaprovar a mesma etapa tenta gravar a mesma
chave, e o serviço vê que ela já existe e não faz nada. O mesmo vale para o emblema,
via `UNIQUE (jornada_id, emblema_id)`.

### A alternativa descartada: confiar em quem publica

`submissao` já só publica `SubmissaoAprovadaEvent` na primeira aprovação. Seria
tentador chamar isso de defesa suficiente e parar aí.

Foi descartada porque **quem publica não sabe o que o outro lado já concedeu**. Duas
consequências concretas:

1. `FaseConcluidaEvent` **sai mais de uma vez por fase**, necessariamente. O aluno
   reabre uma etapa, a fase deixa de estar completa, e ao ser aprovada de novo a fase
   fecha outra vez. `jornada` não tem como decidir calar — ela não sabe se o emblema já
   saiu.
2. Um evento reentregue (redeploy, reprocessamento) passaria batido.

A memória do que já foi concedido tem que ficar do lado de quem concede. É o teste
`ConcessaoDeXpServiceTest.naoDeveCreditarXpDeNovoAoReaprovarEtapaJaAprovada`.

## 4. `@TransactionalEventListener` + `REQUIRES_NEW`: a armadilha

Os dois ouvintes usam:

```java
@TransactionalEventListener                              // roda AFTER_COMMIT
@Transactional(propagation = Propagation.REQUIRES_NEW)   // precisa de transação própria
```

Sem `@TransactionalEventListener`, um `@EventListener` comum rodaria dentro da
transação do professor — e um erro na gamificação faria o parecer dele sumir junto.

Com ele, o método só é chamado **depois** que a transação do professor commitou. Mas
aí não há mais transação aberta: **sem `REQUIRES_NEW` nada seria persistido, e sem erro
nenhum.** É o par de anotações que mais gente esquece de completar.

**O preço:** se a concessão de XP falhar, a aprovação já está commitada e não volta
atrás. É o certo para este domínio — o parecer do professor é o fato que importa, o XP
é consequência. XP perdido se conserta reprocessando; parecer perdido, não.

## 5. Onde mora cada evento, e por quê

`SubmissaoAprovadaEvent` está em `submissao/api/evento/`; `FaseConcluidaEvent`, em
`jornada/api/evento/`. **Nunca em `dominio/evento/`.**

O motivo é a seção 5 do CLAUDE.md: nenhum módulo importa o `dominio` de outro. Se o
evento morasse lá, `gamificacao` precisaria importar `submissao.dominio` só para
escutá-lo, e a fronteira cairia. O evento é contrato público — mesmo raciocínio de um
DTO.

## 6. Consequências

- Nenhuma dependência nova, no backend nem no frontend. `ApplicationEventPublisher` e
  `@TransactionalEventListener` já vêm do Spring.
- Níveis (`gam_nivel`) e emblemas (`gam_emblema`) são configuráveis em banco (RNF14),
  como as fases. Mudar um limiar vale na próxima tela do aluno: `ConquistasService`
  **deriva** o nível do XP na leitura, em vez de ler `gam_pontuacao.nivel_numero`.
- `jrn_etapa` ganhou `obrigatoria` (migration V12). RF34 fala em "todas as etapas
  obrigatórias de uma fase" e não havia como marcar uma etapa como opcional. Toda etapa
  nasce obrigatória; a coluna espera a tela do professor que permita mudar isso.
- Uma fase **sem nenhuma etapa obrigatória não conta como concluída**. Sem essa guarda
  as fases 3 a 5, que ainda não têm etapa cadastrada, nasceriam completas e dariam
  emblema de graça.
- `gam_pontuacao` nasce preguiçosamente, no primeiro crédito — como `jrn_progresso_etapa`
  nasce no primeiro envio. Ausência de linha significa zero XP, nível 1.
- A ordem em que os dois eventos chegam não altera o total: `FaseConcluidaEvent` é
  publicado antes de `SubmissaoAprovadaEvent` (porque `jornada` roda dentro da chamada
  que `submissao` faz), então o XP de fase é creditado primeiro. Cada crédito é
  independente e o nível é recalculado a cada um.

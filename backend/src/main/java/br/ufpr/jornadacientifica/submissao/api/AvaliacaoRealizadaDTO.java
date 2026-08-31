package br.ufpr.jornadacientifica.submissao.api;

import java.time.Instant;
import java.util.UUID;

/**
 * Um parecer que o professor ja registrou, na aba de avaliacoes concluidas.
 *
 * E a contrapartida de {@link PendenteDeAvaliacaoDTO}: a fila mostra o que falta
 * avaliar, esta lista mostra o que ja foi avaliado, com a decisao tomada. Traz o
 * submissaoId para a tela conseguir reabrir a submissao e reler a conversa.
 *
 * decisao vem como String (APROVADO ou REVISAO_NECESSARIA), igual a FeedbackDTO: o
 * enum Decisao e detalhe interno do modulo e nao atravessa a fronteira da api.
 */
public record AvaliacaoRealizadaDTO(
        UUID submissaoId,
        UUID etapaId,
        String etapaNome,
        String alunoNome,
        int numeroVersao,
        Instant enviadaEm,
        String decisao,
        String comentario,
        Instant avaliadoEm) {
}

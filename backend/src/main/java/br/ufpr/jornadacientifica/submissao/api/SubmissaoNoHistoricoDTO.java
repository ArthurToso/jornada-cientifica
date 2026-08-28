package br.ufpr.jornadacientifica.submissao.api;

import java.time.Instant;
import java.util.UUID;

/**
 * Uma submissao no historico da etapa, com o feedback que recebeu (nulo se ainda nao
 * foi avaliada).
 *
 * valorDoMomento marca a submissao que representa o conteudo atual da etapa: a mais
 * recente aprovada ou, se nenhuma foi aprovada, a mais recente enviada (regra 4).
 * Exatamente uma submissao do historico vem com esse campo true.
 */
public record SubmissaoNoHistoricoDTO(
        UUID id,
        int numeroVersao,
        String conteudo,
        int tamanhoCaracteres,
        Instant enviadaEm,
        boolean valorDoMomento,
        FeedbackDTO feedback) {
}

package br.ufpr.jornadacientifica.submissao.api;

import br.ufpr.jornadacientifica.arquivo.api.ArquivoDTO;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Uma submissao no historico da etapa, com o feedback que recebeu (nulo se ainda nao
 * foi avaliada).
 *
 * valorDoMomento marca a submissao que representa o conteudo atual da etapa: a mais
 * recente aprovada ou, se nenhuma foi aprovada, a mais recente enviada (regra 4).
 * Exatamente uma submissao do historico vem com esse campo true.
 *
 * formato diz qual dos dois campos de producao a tela deve mostrar: conteudo (texto)
 * ou arquivos (PDFs). O outro vem nulo/vazio.
 */
public record SubmissaoNoHistoricoDTO(
        UUID id,
        int numeroVersao,
        String formato,
        String conteudo,
        int tamanhoCaracteres,
        List<ArquivoDTO> arquivos,
        Instant enviadaEm,
        boolean valorDoMomento,
        FeedbackDTO feedback) {
}

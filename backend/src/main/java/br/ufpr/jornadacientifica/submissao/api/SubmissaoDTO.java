package br.ufpr.jornadacientifica.submissao.api;

import br.ufpr.jornadacientifica.submissao.dominio.Submissao;

import java.time.Instant;
import java.util.UUID;

public record SubmissaoDTO(
        UUID id,
        UUID jornadaId,
        UUID etapaId,
        int numeroVersao,
        String conteudo,
        int tamanhoCaracteres,
        Instant enviadaEm,
        UUID enviadaPor) {

    public static SubmissaoDTO de(Submissao submissao) {
        return new SubmissaoDTO(
                submissao.getId(),
                submissao.getJornadaId(),
                submissao.getEtapaId(),
                submissao.getNumeroVersao(),
                submissao.getConteudo(),
                submissao.getTamanhoCaracteres(),
                submissao.getEnviadaEm(),
                submissao.getEnviadaPor());
    }
}

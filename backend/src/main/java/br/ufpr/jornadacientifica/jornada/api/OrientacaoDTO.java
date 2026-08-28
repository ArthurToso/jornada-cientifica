package br.ufpr.jornadacientifica.jornada.api;

import br.ufpr.jornadacientifica.jornada.dominio.Orientacao;

import java.time.Instant;
import java.util.UUID;

public record OrientacaoDTO(
        UUID id, UUID faseId, String texto, UUID anexoArquivoId, Instant publicadaEm, Instant atualizadaEm) {

    public static OrientacaoDTO de(Orientacao orientacao) {
        return new OrientacaoDTO(
                orientacao.getId(),
                orientacao.getFaseId(),
                orientacao.getTexto(),
                orientacao.getAnexoArquivoId(),
                orientacao.getPublicadaEm(),
                orientacao.getAtualizadaEm());
    }
}

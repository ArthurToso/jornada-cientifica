package br.ufpr.jornadacientifica.jornada.api;

import br.ufpr.jornadacientifica.jornada.dominio.ProgressoEtapa;

import java.util.UUID;

public record ProgressoEtapaDTO(UUID id, UUID jornadaId, UUID etapaId, String estado) {

    public static ProgressoEtapaDTO de(ProgressoEtapa progressoEtapa) {
        return new ProgressoEtapaDTO(
                progressoEtapa.getId(),
                progressoEtapa.getJornadaId(),
                progressoEtapa.getEtapaId(),
                progressoEtapa.getEstado().name());
    }
}

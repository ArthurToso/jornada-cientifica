package br.ufpr.jornadacientifica.jornada.api;

import br.ufpr.jornadacientifica.jornada.dominio.Jornada;

import java.time.Instant;
import java.util.UUID;

public record JornadaDTO(UUID id, UUID alunoId, int xpTotal, Instant iniciadaEm) {

    public static JornadaDTO de(Jornada jornada) {
        return new JornadaDTO(jornada.getId(), jornada.getAlunoId(), jornada.getXpTotal(), jornada.getIniciadaEm());
    }
}

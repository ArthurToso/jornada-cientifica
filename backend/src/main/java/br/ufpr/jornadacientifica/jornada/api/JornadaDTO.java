package br.ufpr.jornadacientifica.jornada.api;

import br.ufpr.jornadacientifica.jornada.dominio.Jornada;

import java.time.Instant;
import java.util.UUID;

/**
 * Jornada do aluno sem XP: o XP e do modulo gamificacao desde a migration V13
 * (ADR-005). Quem quiser o XP chama GET /api/gamificacao/conquistas.
 */
public record JornadaDTO(UUID id, UUID alunoId, Instant iniciadaEm) {

    public static JornadaDTO de(Jornada jornada) {
        return new JornadaDTO(jornada.getId(), jornada.getAlunoId(), jornada.getIniciadaEm());
    }
}

package br.ufpr.jornadacientifica.turma.api;

import java.time.Instant;
import java.util.UUID;

/** Resultado de matricular ou desmatricular. estado e ATIVA ou INATIVA. */
public record MatriculaDTO(
        UUID id,
        UUID turmaId,
        UUID alunoId,
        String nomeDoAluno,
        String emailDoAluno,
        String estado,
        Instant matriculadoEm) {
}

package br.ufpr.jornadacientifica.turma.api;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** A turma com a lista de alunos ativos. So o professor dono da turma recebe isto. */
public record DetalheTurmaDTO(
        UUID id,
        String nome,
        String codigo,
        String periodo,
        Instant criadaEm,
        List<AlunoNaTurmaDTO> alunos) {
}

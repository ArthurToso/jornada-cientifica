package br.ufpr.jornadacientifica.turma.api;

import java.time.Instant;
import java.util.UUID;

/** Um aluno matriculado, com os dados resolvidos via IdentidadeFacade. */
public record AlunoNaTurmaDTO(UUID alunoId, String nomeCompleto, String emailInstitucional, Instant matriculadoEm) {
}

package br.ufpr.jornadacientifica.turma.api;

import java.time.Instant;
import java.util.UUID;

/**
 * A turma como o ALUNO a enxerga: sem a lista de colegas, com o nome do professor
 * responsavel — que e a informacao que ele precisa para saber quem o avalia.
 */
public record TurmaDoAlunoDTO(
        UUID id, String nome, String codigo, String periodo, String nomeDoProfessor, Instant matriculadoEm) {
}

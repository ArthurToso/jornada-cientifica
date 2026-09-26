package br.ufpr.jornadacientifica.turma.api;

import java.util.UUID;

/**
 * Um aluno cadastrado que nao tem matricula ATIVA em turma nenhuma. RF75.
 *
 * Nome e e-mail vem da IdentidadeFacade; o que este modulo decide e so quem entra na
 * lista. Sem papel e sem dado de turma antiga: o professor precisa reconhecer o aluno,
 * nao ver por onde ele passou.
 */
public record AlunoSemTurmaDTO(UUID alunoId, String nomeCompleto, String emailInstitucional) {
}

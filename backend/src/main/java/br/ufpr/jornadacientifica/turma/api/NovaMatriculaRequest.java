package br.ufpr.jornadacientifica.turma.api;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

/**
 * Corpo do POST que matricula um aluno. Vem o id, e nao o e-mail: desde a JC0077 o
 * professor escolhe o aluno na lista de "alunos sem turma", que ja traz o id de cada
 * um. Digitar o e-mail exato era o passo que travava a entrada de alunos novos.
 */
public record NovaMatriculaRequest(
        @NotNull(message = "alunoId e obrigatorio")
        UUID alunoId) {
}

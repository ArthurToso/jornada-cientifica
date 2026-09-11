package br.ufpr.jornadacientifica.turma.api;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * Corpo do POST que matricula um aluno. Vem o e-mail, e nao o UUID: e o que o
 * professor tem na mao, e a tela nao expoe uma lista de todos os usuarios do sistema.
 */
public record NovaMatriculaRequest(
        @NotBlank(message = "emailDoAluno e obrigatorio")
        @Email(message = "emailDoAluno deve ser um e-mail valido")
        String emailDoAluno) {
}

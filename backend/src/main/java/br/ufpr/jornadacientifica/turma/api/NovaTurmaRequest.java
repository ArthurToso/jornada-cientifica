package br.ufpr.jornadacientifica.turma.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Corpo do POST que cria uma turma. O professor responsavel NAO vem aqui: sai do
 * token, para um professor nao conseguir criar turma no nome de outro.
 */
public record NovaTurmaRequest(
        @NotBlank(message = "nome e obrigatorio")
        @Size(max = 150, message = "nome deve ter no maximo 150 caracteres")
        String nome,

        @NotBlank(message = "codigo e obrigatorio")
        @Size(max = 30, message = "codigo deve ter no maximo 30 caracteres")
        String codigo,

        @NotBlank(message = "periodo e obrigatorio")
        @Size(max = 20, message = "periodo deve ter no maximo 20 caracteres")
        String periodo) {
}

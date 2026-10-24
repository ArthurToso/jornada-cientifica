package br.ufpr.jornadacientifica.identidade.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Novo nome completo. Mesmas regras do cadastro (CadastroRequest).
 *
 * Nao ha campo de e-mail aqui, de proposito (RF60): um "email" mandado no corpo e
 * ignorado pelo Jackson, que por padrao no Spring Boot nao falha com campo desconhecido.
 */
public record AlterarNomeRequest(
        @NotBlank(message = "nome completo e obrigatorio")
        @Size(max = 150, message = "nome completo deve ter no maximo 150 caracteres")
        String nomeCompleto) {
}

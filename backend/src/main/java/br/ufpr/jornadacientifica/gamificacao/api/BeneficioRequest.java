package br.ufpr.jornadacientifica.gamificacao.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

/**
 * Corpo do cadastro e da edicao de um beneficio: os dois pedem os mesmos campos. O
 * anexo nao vem aqui — sobe por rota propria, em multipart, como na orientacao.
 */
public record BeneficioRequest(
        @NotNull(message = "faseId e obrigatorio")
        UUID faseId,

        @NotBlank(message = "titulo e obrigatorio")
        @Size(max = 150, message = "titulo deve ter no maximo 150 caracteres")
        String titulo,

        @NotBlank(message = "descricao e obrigatoria")
        @Size(max = 2000, message = "descricao deve ter no maximo 2000 caracteres")
        String descricao) {
}

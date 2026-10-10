package br.ufpr.jornadacientifica.comunidade.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

/**
 * Corpo do POST de nova postagem (RF42). {@code conteudo} e o Delta do Quill em JSON.
 * As anotacoes so dao a resposta rapida de 400; quem garante a regra e a entidade.
 */
public record NovaPostagemRequest(
        @NotBlank @Size(max = 200) String titulo,
        @NotNull UUID faseId,
        @NotBlank String conteudo) {
}

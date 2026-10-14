package br.ufpr.jornadacientifica.comunidade.api;

import jakarta.validation.constraints.NotBlank;

/**
 * Corpo do POST de comentario (RF45). O limite de 500 caracteres (RF64) nao e uma
 * anotacao {@code @Size} aqui: ele conta o texto ja sem os espacos das pontas, e quem
 * faz essa conta e {@code Comentario.comentar}.
 */
public record NovoComentarioRequest(@NotBlank String conteudo) {
}

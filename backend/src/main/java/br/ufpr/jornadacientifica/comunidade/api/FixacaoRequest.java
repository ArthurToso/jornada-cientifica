package br.ufpr.jornadacientifica.comunidade.api;

import jakarta.validation.constraints.NotNull;

/**
 * Corpo do PUT de fixacao (RF61): {@code true} fixa, {@code false} desafixa.
 *
 * {@code Boolean} com {@code @NotNull}, e nao {@code boolean}: com o tipo primitivo, um
 * corpo vazio viraria {@code false} em silencio e desafixaria sem a pessoa ter pedido.
 */
public record FixacaoRequest(@NotNull Boolean fixada) {
}

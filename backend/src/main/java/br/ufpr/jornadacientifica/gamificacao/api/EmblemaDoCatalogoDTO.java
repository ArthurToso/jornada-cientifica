package br.ufpr.jornadacientifica.gamificacao.api;

/**
 * O emblema de uma fase na visao do professor (RF90). Pela ORDEM da fase, como em
 * gam_emblema.criterio_fase_ordem: a gamificacao nao guarda o id da fase (ADR-005).
 */
public record EmblemaDoCatalogoDTO(int faseOrdem, String nome) {
}

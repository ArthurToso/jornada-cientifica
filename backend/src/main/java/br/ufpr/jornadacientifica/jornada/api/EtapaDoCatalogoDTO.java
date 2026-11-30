package br.ufpr.jornadacientifica.jornada.api;

import java.util.UUID;

/**
 * Uma etapa na visao do professor: o suficiente para mostrar, renomear (RF90) e escrever
 * as dicas (RF22, JC0134). dicas e null quando a etapa nao tem dicas.
 */
public record EtapaDoCatalogoDTO(UUID id, int ordem, String nome, String dicas) {
}

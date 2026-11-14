package br.ufpr.jornadacientifica.jornada.api;

import java.util.UUID;

/** Uma etapa na visao do professor: o suficiente para mostrar e renomear (RF90). */
public record EtapaDoCatalogoDTO(UUID id, int ordem, String nome) {
}

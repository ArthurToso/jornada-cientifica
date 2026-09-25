package br.ufpr.jornadacientifica.jornada.api;

import java.util.List;

/**
 * Uma fase como a tela de cadastro a apresenta, para quem ainda nao tem conta.
 *
 * O endpoint que devolve este DTO e publico, entao ele carrega so o que ja seria dito
 * em voz alta para qualquer visitante: a ordem, o nome da fase e os nomes das etapas.
 * Id, XP, enunciado, dicas e orientacao ficam de fora de proposito.
 */
public record FaseApresentadaDTO(int ordem, String nome, List<String> etapas) {
}

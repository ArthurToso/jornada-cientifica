package br.ufpr.jornadacientifica.jornada.api;

import java.util.UUID;

/**
 * Uma fase na visao de trilha do aluno.
 *
 * desbloqueada: hoje so a Fase 1 e desbloqueada (ver TrilhaService). O desbloqueio
 * sequencial de verdade — liberar a fase seguinte quando todas as etapas da anterior
 * forem aprovadas — ainda nao foi implementado.
 */
public record FaseNaTrilhaDTO(
        UUID id,
        int ordem,
        String nome,
        String descricao,
        int tempoEstimadoMinutos,
        int xpConclusao,
        boolean desbloqueada,
        String estado,
        int totalEtapas,
        int etapasAprovadas) {
}

package br.ufpr.jornadacientifica.jornada.api;

import java.util.UUID;

/**
 * O minimo de uma fase para outro modulo escrever sobre ela: ordem e nome (JC0088). A
 * gamificacao usa na mensagem de resgate de beneficio ("ao concluir a Fase 2 —
 * Especialista em Introducao e Fundamentacao Teorica").
 */
public record FaseResumoDTO(UUID id, int ordem, String nome) {
}

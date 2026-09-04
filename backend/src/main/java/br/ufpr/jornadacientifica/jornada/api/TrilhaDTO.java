package br.ufpr.jornadacientifica.jornada.api;

import java.util.List;
import java.util.UUID;

/**
 * A trilha nao carrega mais o xpTotal: o XP e do modulo gamificacao (ADR-005). A tela
 * do aluno faz duas chamadas — esta, para as fases e os estados, e
 * GET /api/gamificacao/conquistas, para XP, nivel e emblemas.
 */
public record TrilhaDTO(UUID jornadaId, List<FaseNaTrilhaDTO> fases) {
}

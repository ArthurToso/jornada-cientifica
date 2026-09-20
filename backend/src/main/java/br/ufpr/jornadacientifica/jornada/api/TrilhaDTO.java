package br.ufpr.jornadacientifica.jornada.api;

import java.util.List;
import java.util.UUID;

/**
 * A trilha nao carrega mais o xpTotal: o XP e do modulo gamificacao (ADR-005). A tela
 * do aluno faz duas chamadas — esta, para as fases e os estados, e
 * GET /api/gamificacao/conquistas, para XP, nivel e emblemas.
 *
 * faseAtualId: a fase que o aluno retoma pelo botao "Continuar" do dashboard (RF11).
 * Derivada das proprias fases desta lista por SequenciaDeFases, nunca guardada em banco.
 * Pode ser null quando nao ha fase a continuar. E o equivalente, na trilha inteira, do
 * etapaAtualId que DetalheFaseDTO ja traz dentro de uma fase.
 */
public record TrilhaDTO(UUID jornadaId, UUID faseAtualId, List<FaseNaTrilhaDTO> fases) {
}

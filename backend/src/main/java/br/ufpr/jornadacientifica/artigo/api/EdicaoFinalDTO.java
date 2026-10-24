package br.ufpr.jornadacientifica.artigo.api;

import java.util.List;
import java.util.UUID;

/**
 * O rascunho da edicao final do artigo. ultimaVersao e nula enquanto o aluno nunca
 * enviou o artigo final; ai todas as secoes vem da etapa de origem.
 */
public record EdicaoFinalDTO(UUID etapaId, Integer ultimaVersao, List<SecaoEdicaoFinalDTO> secoes) {
}

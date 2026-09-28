package br.ufpr.jornadacientifica.gamificacao.api;

import java.util.List;
import java.util.UUID;

/**
 * Tudo o que a tela de conquistas do aluno precisa, numa chamada so. RF07, RF35.
 *
 * Esta e a resposta que substituiu o {@code xpTotal} que a trilha devolvia antes da
 * migration V13: o XP e o nivel sao do modulo gamificacao, e a tela do aluno compoe as
 * duas chamadas (GET /api/jornada para as fases, esta aqui para a gamificacao).
 *
 * niveis: a escada inteira, em ordem, para a tela desenhar os degraus (RF06).
 * beneficios: os que o aluno ganhou ao concluir fases (RF77, JC0081).
 */
public record ConquistasDTO(
        UUID jornadaId,
        int xpTotal,
        ProgressoDeNivelDTO nivel,
        List<NivelDTO> niveis,
        List<EmblemaDTO> emblemas,
        int emblemasObtidos,
        int totalDeEmblemas,
        List<BeneficioConquistadoDTO> beneficios) {
}

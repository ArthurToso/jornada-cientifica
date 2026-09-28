package br.ufpr.jornadacientifica.gamificacao.api;

import br.ufpr.jornadacientifica.arquivo.api.ArquivoDTO;

import java.util.UUID;

/**
 * Um beneficio na introducao da fase, visto pelo aluno (RF13, RF77): o que ele ganha ao
 * concluir a fase. conquistado diz se ele ja recebeu.
 */
public record BeneficioDaFaseDTO(
        UUID beneficioId,
        String titulo,
        String descricao,
        ArquivoDTO anexo,
        boolean conquistado) {
}

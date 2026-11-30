package br.ufpr.jornadacientifica.jornada.api;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * Corpo de PUT /api/professor/fases/{faseId}/dicas. JC0134.
 *
 * Mesmo formato de {@link NomesDaFaseRequest}: so as etapas que mudaram vem na lista.
 * O @Valid na lista faz o Bean Validation conferir o tamanho de cada item.
 */
public record DicasDaFaseRequest(
        @NotNull(message = "a lista de etapas e obrigatoria")
        List<@Valid DicasDaEtapaRequest> etapas) {
}

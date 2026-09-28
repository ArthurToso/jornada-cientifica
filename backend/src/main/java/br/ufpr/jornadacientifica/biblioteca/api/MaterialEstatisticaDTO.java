package br.ufpr.jornadacientifica.biblioteca.api;

import java.util.UUID;

public record MaterialEstatisticaDTO(
        UUID materialId,
        String titulo,
        UUID faseId,
        long visualizacoes,
        long downloads) {
}

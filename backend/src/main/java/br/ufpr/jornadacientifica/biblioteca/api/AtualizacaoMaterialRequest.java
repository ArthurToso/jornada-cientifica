package br.ufpr.jornadacientifica.biblioteca.api;

import java.util.UUID;

public record AtualizacaoMaterialRequest(
        String titulo,
        String descricao,
        UUID faseId,
        String categoria) {
}

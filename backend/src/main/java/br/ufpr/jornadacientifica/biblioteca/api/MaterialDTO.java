package br.ufpr.jornadacientifica.biblioteca.api;

import br.ufpr.jornadacientifica.arquivo.api.ArquivoDTO;
import br.ufpr.jornadacientifica.biblioteca.dominio.Material;

import java.time.Instant;
import java.util.UUID;

public record MaterialDTO(
        UUID id,
        String titulo,
        String descricao,
        UUID faseId,
        String categoria,
        boolean visivel,
        Instant publicadoEm,
        ArquivoDTO arquivo) {

    public static MaterialDTO de(Material material, ArquivoDTO arquivo) {
        return new MaterialDTO(
                material.getId(), material.getTitulo(), material.getDescricao(), material.getFaseId(),
                material.getCategoria(), material.isVisivel(), material.getPublicadoEm(), arquivo);
    }
}

package br.ufpr.jornadacientifica.artigo.api;

import java.util.List;
import java.util.UUID;

public record ArtigoPreviewDTO(
        UUID jornadaId,
        int faseLimite,
        String autor,
        String email,
        String curso,
        String universidade,
        List<SecaoPreviewDTO> secoes,
        List<ReferenciaBibliograficaDTO> referencias) {
}

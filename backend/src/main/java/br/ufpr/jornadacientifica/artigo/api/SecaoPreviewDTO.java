package br.ufpr.jornadacientifica.artigo.api;

import java.util.List;
import java.util.UUID;

public record SecaoPreviewDTO(
        String chave,
        String titulo,
        UUID etapaId,
        String formato,
        String conteudo,
        List<FiguraDTO> figuras) {
}

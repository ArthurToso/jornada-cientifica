package br.ufpr.jornadacientifica.artigo.api;

import java.util.List;
import java.util.UUID;

public record ArtigoMontadoDTO(UUID jornadaId, List<SecaoArtigoDTO> secoes) {
}

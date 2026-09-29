package br.ufpr.jornadacientifica.artigo.api;

import java.time.Instant;
import java.util.UUID;

public record ReferenciaBibliograficaDTO(
        UUID id, String titulo, String autores, Integer ano, String veiculo, String doi,
        UUID arquivoId, Instant criadoEm, TipoReferencia tipo, String url) {
}

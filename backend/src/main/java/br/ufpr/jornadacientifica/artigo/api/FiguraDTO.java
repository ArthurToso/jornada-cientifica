package br.ufpr.jornadacientifica.artigo.api;

import java.time.Instant;
import java.util.UUID;

public record FiguraDTO(UUID id, UUID etapaId, UUID arquivoId, String legenda, String fonte, int ordem, Instant criadaEm) {
}

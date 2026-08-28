package br.ufpr.jornadacientifica.jornada.api;

import java.util.List;
import java.util.UUID;

public record TrilhaDTO(UUID jornadaId, int xpTotal, List<FaseNaTrilhaDTO> fases) {
}

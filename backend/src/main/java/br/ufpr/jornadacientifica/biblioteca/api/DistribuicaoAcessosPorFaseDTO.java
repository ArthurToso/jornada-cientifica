package br.ufpr.jornadacientifica.biblioteca.api;

import java.util.UUID;

public record DistribuicaoAcessosPorFaseDTO(UUID faseId, long acessos) {
}

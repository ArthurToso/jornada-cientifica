package br.ufpr.jornadacientifica.comunidade.api;

import java.time.Instant;
import java.util.UUID;

/**
 * Uma linha da listagem do forum (RF43). Nao leva o conteudo: a lista mostra so titulo,
 * fase, autor e data, e o texto completo vem ao abrir a postagem (RF44).
 */
public record PostagemResumoDTO(
        UUID id,
        String titulo,
        UUID faseId,
        int ordemFase,
        String nomeFase,
        UUID autorId,
        String nomeAutor,
        Instant publicadaEm,
        /** Fixada pelo professor no topo da lista. RF61 */
        boolean fixada) {
}

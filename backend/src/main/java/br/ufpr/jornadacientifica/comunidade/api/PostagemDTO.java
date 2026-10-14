package br.ufpr.jornadacientifica.comunidade.api;

import java.time.Instant;
import java.util.UUID;

/** Postagem completa, com o conteudo em Delta (RF44). */
public record PostagemDTO(
        UUID id,
        String titulo,
        UUID faseId,
        int ordemFase,
        String nomeFase,
        UUID autorId,
        String nomeAutor,
        Instant publicadaEm,
        String conteudo,
        /** O usuario que pediu pode excluir esta postagem? Mostra ou esconde o botao. RF46, RF47 */
        boolean podeExcluir,
        /** Fixada pelo professor no topo da lista. RF61 */
        boolean fixada,
        /** O usuario que pediu pode fixar ou desafixar? So professor. RF61 */
        boolean podeFixar) {
}

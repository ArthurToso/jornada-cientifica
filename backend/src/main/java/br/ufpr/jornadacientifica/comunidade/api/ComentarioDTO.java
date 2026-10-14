package br.ufpr.jornadacientifica.comunidade.api;

import java.time.Instant;
import java.util.UUID;

/** Um comentario como a tela mostra: autor, texto e quando foi publicado (RF45, RF65). */
public record ComentarioDTO(
        UUID id,
        UUID postagemId,
        UUID autorId,
        String nomeAutor,
        String conteudo,
        Instant publicadoEm,
        /** O usuario que pediu pode excluir este comentario? RF46, RF47 */
        boolean podeExcluir) {
}

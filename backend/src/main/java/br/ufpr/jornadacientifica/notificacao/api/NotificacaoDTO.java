package br.ufpr.jornadacientifica.notificacao.api;

import br.ufpr.jornadacientifica.notificacao.dominio.Notificacao;

import java.time.Instant;
import java.util.UUID;

/**
 * Um aviso como o sino o mostra. O link e a rota do frontend para onde o clique leva;
 * lida e derivada de lidaEm, para a tela nao precisar comparar data com null.
 */
public record NotificacaoDTO(
        UUID id,
        String tipo,
        String titulo,
        String texto,
        String link,
        boolean lida,
        Instant criadaEm) {

    public static NotificacaoDTO de(Notificacao notificacao) {
        return new NotificacaoDTO(
                notificacao.getId(),
                notificacao.getTipo().name(),
                notificacao.getTitulo(),
                notificacao.getTexto(),
                notificacao.getLink(),
                notificacao.isLida(),
                notificacao.getCriadaEm());
    }
}

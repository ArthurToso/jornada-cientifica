package br.ufpr.jornadacientifica.gamificacao.api;

import br.ufpr.jornadacientifica.gamificacao.dominio.NotificacaoDeNivel;

import java.time.Instant;
import java.util.UUID;

/** Aviso de que o aluno subiu de nivel. RF36. */
public record NotificacaoDeNivelDTO(
        UUID id, int nivelNumero, String nivelNome, boolean lida, Instant criadaEm) {

    public static NotificacaoDeNivelDTO de(NotificacaoDeNivel notificacao) {
        return new NotificacaoDeNivelDTO(
                notificacao.getId(),
                notificacao.getNivelNumero(),
                notificacao.getNivelNome(),
                notificacao.isLida(),
                notificacao.getCriadaEm());
    }
}

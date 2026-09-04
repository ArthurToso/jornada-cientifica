package br.ufpr.jornadacientifica.gamificacao.api;

import java.time.Instant;

/**
 * Um emblema na tela de conquistas. RF35, RF07.
 *
 * A tela mostra os obtidos E os bloqueados, entao o catalogo inteiro vem na resposta
 * com {@code obtido} dizendo qual e qual — um emblema bloqueado ainda precisa de nome
 * e descricao, senao o aluno nao sabe o que perseguir. {@code conquistadoEm} e nulo
 * enquanto o emblema esta bloqueado.
 */
public record EmblemaDTO(
        String codigo,
        String nome,
        String descricao,
        String icone,
        int faseOrdem,
        boolean obtido,
        Instant conquistadoEm) {
}

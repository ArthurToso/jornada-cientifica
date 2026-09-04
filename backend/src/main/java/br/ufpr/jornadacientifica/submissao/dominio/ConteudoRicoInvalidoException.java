package br.ufpr.jornadacientifica.submissao.dominio;

import br.ufpr.jornadacientifica.comum.excecao.RequisicaoInvalidaException;

/**
 * O Delta enviado nao e valido, ou usa formatacao fora da toolbar permitida.
 *
 * Mora em {@code dominio} e nao em {@code aplicacao} — ao contrario de
 * ConteudoInvalidoException — porque quem a lanca e ConteudoRico, que e regra de
 * dominio pura e nao pode depender da camada de aplicacao.
 */
public class ConteudoRicoInvalidoException extends RequisicaoInvalidaException {

    public ConteudoRicoInvalidoException(String mensagem) {
        super(mensagem);
    }
}

package br.ufpr.jornadacientifica.comunidade.aplicacao;

import br.ufpr.jornadacientifica.comum.excecao.RequisicaoInvalidaException;

/** Postagem recusada por dado invalido. Vira 400 no tratador central de {@code comum}. */
public class PostagemInvalidaException extends RequisicaoInvalidaException {

    public PostagemInvalidaException(String mensagem) {
        super(mensagem);
    }
}

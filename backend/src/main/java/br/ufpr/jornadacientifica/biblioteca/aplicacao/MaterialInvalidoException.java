package br.ufpr.jornadacientifica.biblioteca.aplicacao;

import br.ufpr.jornadacientifica.comum.excecao.RequisicaoInvalidaException;

public class MaterialInvalidoException extends RequisicaoInvalidaException {

    public MaterialInvalidoException(String mensagem) {
        super(mensagem);
    }
}

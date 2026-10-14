package br.ufpr.jornadacientifica.comunidade.aplicacao;

import br.ufpr.jornadacientifica.comum.excecao.RequisicaoInvalidaException;

/** Comentario recusado por texto vazio ou longo demais. Vira 400 no tratador de {@code comum}. */
public class ComentarioInvalidoException extends RequisicaoInvalidaException {

    public ComentarioInvalidoException(String mensagem) {
        super(mensagem);
    }
}

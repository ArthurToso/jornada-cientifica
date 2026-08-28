package br.ufpr.jornadacientifica.arquivo.aplicacao;

import br.ufpr.jornadacientifica.comum.excecao.RequisicaoInvalidaException;

/** Lancada quando o arquivo enviado nao pode ser aceito ou gravado. */
public class ArquivoInvalidoException extends RequisicaoInvalidaException {

    public ArquivoInvalidoException(String mensagem) {
        super(mensagem);
    }
}

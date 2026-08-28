package br.ufpr.jornadacientifica.submissao.aplicacao;

import br.ufpr.jornadacientifica.comum.excecao.RequisicaoInvalidaException;

/**
 * Lancada quando o professor pede revisao sem escrever o comentario que explica ao
 * aluno o que precisa ser corrigido.
 */
public class ComentarioObrigatorioException extends RequisicaoInvalidaException {

    public ComentarioObrigatorioException(String mensagem) {
        super(mensagem);
    }
}

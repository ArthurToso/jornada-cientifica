package br.ufpr.jornadacientifica.turma.aplicacao;

import br.ufpr.jornadacientifica.comum.excecao.RequisicaoInvalidaException;

/**
 * Quem o professor tentou matricular nao serve: e-mail que nao existe, ou usuario que
 * existe mas e PROFESSOR. Erro do que veio na requisicao — 400.
 */
public class MatriculaInvalidaException extends RequisicaoInvalidaException {

    public MatriculaInvalidaException(String mensagem) {
        super(mensagem);
    }
}

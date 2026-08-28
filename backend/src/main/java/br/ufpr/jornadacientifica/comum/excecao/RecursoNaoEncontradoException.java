package br.ufpr.jornadacientifica.comum.excecao;

/**
 * Lancada quando um recurso solicitado nao existe ou nao pertence ao usuario autenticado.
 */
public class RecursoNaoEncontradoException extends RuntimeException {

    public RecursoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}

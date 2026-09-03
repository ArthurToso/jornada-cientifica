package br.ufpr.jornadacientifica.identidade.dominio;

import br.ufpr.jornadacientifica.comum.excecao.ConflitoDeEstadoException;

/**
 * E-mail institucional ja usado por outra conta. Herda de ConflitoDeEstadoException para
 * o GlobalExceptionHandler responder 409 sem precisar conhecer o modulo identidade.
 */
public class EmailJaCadastradoException extends ConflitoDeEstadoException {

    public EmailJaCadastradoException(String mensagem) {
        super(mensagem);
    }
}

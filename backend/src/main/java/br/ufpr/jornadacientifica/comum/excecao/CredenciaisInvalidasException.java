package br.ufpr.jornadacientifica.comum.excecao;

/**
 * Lancada quando o e-mail institucional ou a senha informados no login nao conferem.
 */
public class CredenciaisInvalidasException extends RuntimeException {

    public CredenciaisInvalidasException(String mensagem) {
        super(mensagem);
    }
}

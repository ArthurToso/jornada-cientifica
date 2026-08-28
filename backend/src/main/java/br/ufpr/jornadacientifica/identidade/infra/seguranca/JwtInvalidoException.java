package br.ufpr.jornadacientifica.identidade.infra.seguranca;

/**
 * Lancada quando um token JWT esta ausente de assinatura valida, malformado ou expirado.
 */
public class JwtInvalidoException extends RuntimeException {

    public JwtInvalidoException(String mensagem) {
        super(mensagem);
    }
}

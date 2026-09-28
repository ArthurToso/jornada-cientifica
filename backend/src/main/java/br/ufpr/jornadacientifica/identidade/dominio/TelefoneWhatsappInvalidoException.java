package br.ufpr.jornadacientifica.identidade.dominio;

import br.ufpr.jornadacientifica.comum.excecao.RequisicaoInvalidaException;

/**
 * O telefone de WhatsApp digitado nao e um numero brasileiro valido. Herda de
 * RequisicaoInvalidaException para o GlobalExceptionHandler responder 400 sem conhecer o
 * modulo identidade.
 */
public class TelefoneWhatsappInvalidoException extends RequisicaoInvalidaException {

    public TelefoneWhatsappInvalidoException(String mensagem) {
        super(mensagem);
    }
}

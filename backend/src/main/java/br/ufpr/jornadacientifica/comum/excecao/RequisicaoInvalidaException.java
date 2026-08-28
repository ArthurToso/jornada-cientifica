package br.ufpr.jornadacientifica.comum.excecao;

/**
 * Base das excecoes que significam "o que veio na requisicao nao serve" — respondidas
 * como 400 pelo GlobalExceptionHandler.
 *
 * Existe para o handler central poder tratar um caso generico sem importar
 * {@code aplicacao} de outro modulo (isso violaria a regra de fronteira). Cada modulo
 * estende esta classe com um nome que diz o que exatamente estava errado.
 */
public class RequisicaoInvalidaException extends RuntimeException {

    public RequisicaoInvalidaException(String mensagem) {
        super(mensagem);
    }
}

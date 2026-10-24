package br.ufpr.jornadacientifica.artigo.aplicacao;

import br.ufpr.jornadacientifica.comum.excecao.ConflitoDeEstadoException;

/**
 * O artigo precisa de uma secao que o aluno ainda nao enviou (ou cuja etapa nao esta
 * cadastrada). E conflito com o estado da jornada, e nao erro do pedido: por isso 409,
 * com o codigo SECAO_OBRIGATORIA_AUSENTE para a tela orientar o aluno. Antes da JC0066
 * estendia RuntimeException e chegava ao navegador como 500.
 */
public class SecaoObrigatoriaAusenteException extends ConflitoDeEstadoException {

    public SecaoObrigatoriaAusenteException(String mensagem) {
        super(mensagem, "SECAO_OBRIGATORIA_AUSENTE");
    }
}

package br.ufpr.jornadacientifica.notificacao.aplicacao;

import br.ufpr.jornadacientifica.comum.excecao.RequisicaoInvalidaException;

/** Pagina negativa ou tamanho fora de 1 a 50 na lista de notificacoes. Vira 400. */
public class PaginacaoInvalidaException extends RequisicaoInvalidaException {

    public PaginacaoInvalidaException(String mensagem) {
        super(mensagem);
    }
}

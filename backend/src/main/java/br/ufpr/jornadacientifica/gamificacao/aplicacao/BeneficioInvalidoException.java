package br.ufpr.jornadacientifica.gamificacao.aplicacao;

import br.ufpr.jornadacientifica.comum.excecao.RequisicaoInvalidaException;

/**
 * O que veio no cadastro do beneficio nao serve: fase que nao existe, anexo vazio ou
 * de tipo nao aceito. Erro do que veio na requisicao — 400.
 */
public class BeneficioInvalidoException extends RequisicaoInvalidaException {

    public BeneficioInvalidoException(String mensagem) {
        super(mensagem);
    }
}

package br.ufpr.jornadacientifica.submissao.aplicacao;

import br.ufpr.jornadacientifica.comum.excecao.RequisicaoInvalidaException;

/**
 * Lancada quando o conteudo de uma submissao nao atende as regras da etapa (tipo de
 * producao nao suportado, tamanho fora do minimo/maximo configurado).
 */
public class ConteudoInvalidoException extends RequisicaoInvalidaException {

    public ConteudoInvalidoException(String mensagem) {
        super(mensagem);
    }
}

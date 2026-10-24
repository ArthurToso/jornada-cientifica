package br.ufpr.jornadacientifica.submissao.dominio;

import br.ufpr.jornadacientifica.comum.excecao.RequisicaoInvalidaException;

/**
 * O JSON do artigo final nao tem a forma esperada (lista de secoes, cada uma com
 * chave, etapa de origem, formato e conteudo). Mesmo motivo de
 * ConteudoRicoInvalidoException para morar em {@code dominio}: quem a lanca e
 * ConteudoArtigoFinal, que e regra de dominio pura.
 */
public class ConteudoArtigoFinalInvalidoException extends RequisicaoInvalidaException {

    public ConteudoArtigoFinalInvalidoException(String mensagem) {
        super(mensagem);
    }
}

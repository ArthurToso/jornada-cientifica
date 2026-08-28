package br.ufpr.jornadacientifica.submissao.aplicacao;

/**
 * Lancada quando o conteudo de uma submissao nao atende as regras da etapa (tipo de
 * producao nao suportado, tamanho fora do minimo/maximo configurado).
 */
public class ConteudoInvalidoException extends RuntimeException {

    public ConteudoInvalidoException(String mensagem) {
        super(mensagem);
    }
}

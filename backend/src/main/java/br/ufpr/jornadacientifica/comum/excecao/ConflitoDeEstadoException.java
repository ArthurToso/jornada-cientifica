package br.ufpr.jornadacientifica.comum.excecao;

/**
 * Lancada quando uma acao conflita com o estado atual de algo que mudou nesse meio
 * tempo — ex: avaliar uma submissao que deixou de ser a versao mais recente da etapa.
 * Pensada pra ser reaproveitada em outros pontos de conflito de concorrencia (lock
 * otimista, constraint de versao duplicada) quando o controller for implementado.
 */
public class ConflitoDeEstadoException extends RuntimeException {

    public ConflitoDeEstadoException(String mensagem) {
        super(mensagem);
    }
}

package br.ufpr.jornadacientifica.jornada.dominio;

/**
 * Lancada quando um metodo de transicao de {@link ProgressoEtapa} e chamado a partir
 * de um estado que nao permite aquela transicao (ex: aprovar() sem a etapa estar
 * EM_ANALISE).
 */
public class TransicaoInvalidaException extends RuntimeException {

    public TransicaoInvalidaException(String mensagem) {
        super(mensagem);
    }
}

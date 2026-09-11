package br.ufpr.jornadacientifica.comum.excecao;

/**
 * Lancada quando uma acao conflita com o estado atual de algo que mudou nesse meio
 * tempo — ex: avaliar uma submissao que deixou de ser a versao mais recente da etapa.
 * Pensada pra ser reaproveitada em outros pontos de conflito de concorrencia (lock
 * otimista, constraint de versao duplicada) quando o controller for implementado.
 *
 * O {@code codigo} e opcional e serve para o FRONTEND distinguir um 409 de outro sem
 * casar a string da mensagem: quando presente, o GlobalExceptionHandler o publica como
 * a propriedade {@code codigo} do ProblemDetail. Mensagem e texto para humanos e pode
 * ser reescrita a qualquer momento; codigo e contrato.
 *
 * Fica aqui, em {@code comum}, e nao no modulo que lanca, porque o handler central
 * precisa le-lo sem importar {@code aplicacao} de outro modulo — mesmo raciocinio de
 * {@link RequisicaoInvalidaException}.
 */
public class ConflitoDeEstadoException extends RuntimeException {

    private final String codigo;

    public ConflitoDeEstadoException(String mensagem) {
        this(mensagem, null);
    }

    public ConflitoDeEstadoException(String mensagem, String codigo) {
        super(mensagem);
        this.codigo = codigo;
    }

    /** Null quando o conflito nao tem tratamento especial na tela. */
    public String getCodigo() {
        return codigo;
    }
}

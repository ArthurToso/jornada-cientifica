package br.ufpr.jornadacientifica.comum.api;

import br.ufpr.jornadacientifica.comum.excecao.ConflitoDeEstadoException;
import br.ufpr.jornadacientifica.comum.excecao.CredenciaisInvalidasException;
import br.ufpr.jornadacientifica.comum.excecao.RecursoNaoEncontradoException;
import br.ufpr.jornadacientifica.comum.excecao.RequisicaoInvalidaException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;

/**
 * Ponto unico de tratamento de excecoes da aplicacao, respondendo no formato RFC 7807.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(CredenciaisInvalidasException.class)
    public ProblemDetail tratarCredenciaisInvalidas(CredenciaisInvalidasException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, ex.getMessage());
    }

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ProblemDetail tratarRecursoNaoEncontrado(RecursoNaoEncontradoException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    /**
     * O {@code codigo} so entra na resposta quando a excecao traz um. E o que permite
     * a tela reagir de forma especifica a UM conflito (hoje, ALUNO_SEM_TURMA) sem
     * casar o texto da mensagem, que e escrito para humanos e pode mudar.
     */
    @ExceptionHandler(ConflitoDeEstadoException.class)
    public ProblemDetail tratarConflitoDeEstado(ConflitoDeEstadoException ex) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        if (ex.getCodigo() != null) {
            problema.setProperty("codigo", ex.getCodigo());
        }
        return problema;
    }

    /**
     * Cobre as subclasses de cada modulo (conteudo fora das regras da etapa, comentario
     * faltando numa revisao, anexo invalido): erro do que veio na requisicao, 400.
     */
    @ExceptionHandler(RequisicaoInvalidaException.class)
    public ProblemDetail tratarRequisicaoInvalida(RequisicaoInvalidaException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    /**
     * Lancada pelo JPA quando o @Version de uma entidade detecta que outra transacao
     * ja alterou aquela linha. Sem este handler cairia no catch generico e viraria 500,
     * escondendo do cliente que a acao dele so precisa ser refeita.
     */
    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ProblemDetail tratarConflitoDeConcorrencia(ObjectOptimisticLockingFailureException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
                "Este item foi alterado por outra acao enquanto voce trabalhava nele. Tente de novo.");
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ProblemDetail tratarAcessoNegado(AccessDeniedException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN,
                "Voce nao tem permissao para acessar este recurso.");
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail tratarValidacao(MethodArgumentNotValidException ex) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST, "Dados invalidos.");
        List<FieldError> errosDeCampo = ex.getBindingResult().getFieldErrors();
        for (FieldError erro : errosDeCampo) {
            problema.setProperty(erro.getField(), erro.getDefaultMessage());
        }
        return problema;
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail tratarErroInesperado(Exception ex) {
        return ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR, "Erro interno inesperado.");
    }
}

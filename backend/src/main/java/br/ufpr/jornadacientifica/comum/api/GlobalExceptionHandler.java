package br.ufpr.jornadacientifica.comum.api;

import br.ufpr.jornadacientifica.comum.excecao.ConflitoDeEstadoException;
import br.ufpr.jornadacientifica.comum.excecao.CredenciaisInvalidasException;
import br.ufpr.jornadacientifica.comum.excecao.RecursoNaoEncontradoException;
import br.ufpr.jornadacientifica.comum.excecao.RequisicaoInvalidaException;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.List;

/**
 * Ponto unico de tratamento de excecoes da aplicacao, respondendo no formato RFC 7807.
 *
 * ARMADILHA (JC0091): o tratador de Exception.class, no fim, pega TUDO o que nao tem
 * tratador mais especifico — inclusive as excecoes que o proprio Spring MVC lanca antes
 * de chegar ao controller (rota inexistente, metodo errado, JSON quebrado). Essas ja
 * sabem o status certo; sem tratador, o Spring responderia 404, 405 ou 400 sozinho. Com
 * o generico no caminho, todas viravam 500. Por isso cada uma tem o seu tratador aqui,
 * e um erro novo do Spring que passe a aparecer entra do mesmo jeito.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger LOG = LoggerFactory.getLogger(GlobalExceptionHandler.class);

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

    // --- erros do proprio Spring MVC, antes de chegar ao controller (JC0091) -------

    /**
     * Rota que nao existe. Sao duas excecoes para o mesmo caso: com o mapeamento de
     * arquivos estaticos ligado (o padrao do Spring Boot), um caminho sem controller cai
     * nele e vira NoResourceFoundException; sem ele, o DispatcherServlet lanca
     * NoHandlerFoundException.
     */
    @ExceptionHandler({NoResourceFoundException.class, NoHandlerFoundException.class})
    public ProblemDetail tratarRotaInexistente(Exception ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, "Rota nao encontrada.");
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ProblemDetail tratarMetodoNaoSuportado(HttpRequestMethodNotSupportedException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.METHOD_NOT_ALLOWED,
                "Metodo " + ex.getMethod() + " nao e aceito nesta rota.");
    }

    /**
     * Um valor do caminho ou da query que nao converte para o tipo do parametro: um
     * UUID malformado em /fases/{faseId}, um texto em ?pagina=.
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail tratarParametroDeTipoErrado(MethodArgumentTypeMismatchException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                "Valor invalido para o parametro " + ex.getName() + ".");
    }

    /** Corpo que nao e um JSON valido, ou que nao cabe no record esperado. */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail tratarCorpoIlegivel(HttpMessageNotReadableException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                "O corpo da requisicao nao e um JSON valido para esta rota.");
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ProblemDetail tratarTipoDeConteudoNaoSuportado(HttpMediaTypeNotSupportedException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                "Tipo de conteudo nao aceito nesta rota.");
    }

    // --- o resto -----------------------------------------------------------------

    /**
     * O que sobrou e falha do servidor de verdade. A resposta nao revela nada da causa,
     * mas o log registra a excecao inteira com metodo e rota — sem isso, um 500 durante
     * a demonstracao nao deixaria rastro nenhum para investigar.
     */
    @ExceptionHandler(Exception.class)
    public ProblemDetail tratarErroInesperado(Exception ex, HttpServletRequest requisicao) {
        LOG.error("Erro inesperado em {} {}", requisicao.getMethod(), requisicao.getRequestURI(), ex);
        return ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR, "Erro interno inesperado.");
    }
}

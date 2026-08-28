package br.ufpr.jornadacientifica.jornada.api;

/**
 * Resultado de registrar a avaliacao de uma etapa. primeiraAprovacao diz pra quem
 * chamou a Facade (o FeedbackService de submissao, na fatia seguinte) se e a hora de
 * publicar o evento de extensao (SubmissaoAprovadaEvent) — so na primeira aprovacao.
 */
public record ResultadoAvaliacaoDTO(String estadoResultante, boolean primeiraAprovacao) {
}

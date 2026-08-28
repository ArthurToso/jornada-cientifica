package br.ufpr.jornadacientifica.submissao.api;

import br.ufpr.jornadacientifica.submissao.dominio.Feedback;

import java.time.Instant;
import java.util.UUID;

public record FeedbackDTO(
        UUID id, UUID submissaoId, UUID professorId, String decisao, String comentario, Instant avaliadoEm) {

    public static FeedbackDTO de(Feedback feedback) {
        return new FeedbackDTO(
                feedback.getId(),
                feedback.getSubmissaoId(),
                feedback.getProfessorId(),
                feedback.getDecisao().name(),
                feedback.getComentario(),
                feedback.getAvaliadoEm());
    }
}

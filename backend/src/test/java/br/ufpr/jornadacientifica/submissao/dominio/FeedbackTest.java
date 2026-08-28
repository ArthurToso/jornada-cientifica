package br.ufpr.jornadacientifica.submissao.dominio;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FeedbackTest {

    private final UUID submissaoId = UUID.randomUUID();
    private final UUID professorId = UUID.randomUUID();

    @Test
    void deveCriarFeedbackComDataDeAvaliacaoPreenchida() {
        Feedback feedback = new Feedback(submissaoId, professorId, Decisao.APROVADO, "Bom titulo.");

        assertThat(feedback.getId()).isNotNull();
        assertThat(feedback.getSubmissaoId()).isEqualTo(submissaoId);
        assertThat(feedback.getProfessorId()).isEqualTo(professorId);
        assertThat(feedback.getDecisao()).isEqualTo(Decisao.APROVADO);
        assertThat(feedback.getComentario()).isEqualTo("Bom titulo.");
        assertThat(feedback.getAvaliadoEm()).isNotNull();
    }

    @Test
    void naoDevePermitirCriarFeedbackSemCamposObrigatorios() {
        assertThatThrownBy(() -> new Feedback(null, professorId, Decisao.APROVADO, "Comentario"))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new Feedback(submissaoId, null, Decisao.APROVADO, "Comentario"))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new Feedback(submissaoId, professorId, null, "Comentario"))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new Feedback(submissaoId, professorId, Decisao.APROVADO, null))
                .isInstanceOf(NullPointerException.class);
    }
}

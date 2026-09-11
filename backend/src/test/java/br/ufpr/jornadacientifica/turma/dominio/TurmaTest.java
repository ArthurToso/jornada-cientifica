package br.ufpr.jornadacientifica.turma.dominio;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Regra 6 na sua forma mais crua: a turma sabe de quem ela e. Tudo o que autoriza um
 * professor a mexer numa turma comeca nesta pergunta.
 */
class TurmaTest {

    private final UUID professor = UUID.randomUUID();
    private final UUID outroProfessor = UUID.randomUUID();

    @Test
    void turmaPertenceAoProfessorQueACriou() {
        Turma turma = new Turma("Metodologia Cientifica", "TADS-MC-2026-1", "2026/1", professor);

        assertThat(turma.pertenceAo(professor)).isTrue();
    }

    @Test
    void turmaNaoPertenceAOutroProfessor() {
        Turma turma = new Turma("Metodologia Cientifica", "TADS-MC-2026-1", "2026/1", professor);

        assertThat(turma.pertenceAo(outroProfessor)).isFalse();
    }

    @Test
    void turmaNaoNasceSemProfessorResponsavel() {
        assertThatThrownBy(() -> new Turma("Metodologia Cientifica", "TADS-MC-2026-1", "2026/1", null))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("professorId");
    }
}

package br.ufpr.jornadacientifica.identidade.dominio;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PerfilAcademicoTest {

    @Test
    void professorNaoPodeCadastrarPerfilDeAluno() {
        Usuario professor = new Usuario("Professor", "professor@ufpr.br", "hash", Papel.PROFESSOR);

        assertThatThrownBy(() -> professor.definirPerfilAcademico("TADS", "UFPR"))
                .isInstanceOf(IllegalStateException.class);
    }
}

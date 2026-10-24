package br.ufpr.jornadacientifica.identidade.dominio;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PerfilAcademicoTest {

    @Test
    void professorNaoPodeCadastrarPerfilDeAluno() {
        Usuario professor = new Usuario("Professor", "professor@ufpr.br", "hash", Papel.PROFESSOR);

        assertThatThrownBy(() -> professor.definirPerfilAcademico("TADS"))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void alunoGuardaOCursoSemEspacosNasPontas() {
        Usuario aluno = new Usuario("Aluno", "aluno@ufpr.br", "hash", Papel.ALUNO);

        aluno.definirPerfilAcademico("  TADS  ");

        assertThat(aluno.getCurso()).isEqualTo("TADS");
    }
}

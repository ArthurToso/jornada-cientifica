package br.ufpr.jornadacientifica.submissao.aplicacao;

import br.ufpr.jornadacientifica.turma.TurmaFacade;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * O ponto unico da regra 6 dentro de {@code submissao}.
 *
 * Existe porque os outros testes deste modulo MOCKAM esta classe — se ela voltasse a
 * retornar {@code true} fixo, nenhum deles reclamaria. Este teste e o que garante que
 * a resposta vem mesmo da TurmaFacade.
 */
class VerificacaoVinculoProfessorAlunoTest {

    private final TurmaFacade turmaFacade = mock(TurmaFacade.class);
    private final VerificacaoVinculoProfessorAluno verificacao =
            new VerificacaoVinculoProfessorAluno(turmaFacade);

    private final UUID professorId = UUID.randomUUID();
    private final UUID alunoId = UUID.randomUUID();

    @Test
    void permiteQuandoOAlunoEDeUmaTurmaDoProfessor() {
        when(turmaFacade.professorEnsinaAluno(professorId, alunoId)).thenReturn(true);

        assertThat(verificacao.professorPodeAvaliarAluno(professorId, alunoId)).isTrue();
    }

    @Test
    void recusaQuandoOAlunoNaoEDeNenhumaTurmaDoProfessor() {
        when(turmaFacade.professorEnsinaAluno(professorId, alunoId)).thenReturn(false);

        assertThat(verificacao.professorPodeAvaliarAluno(professorId, alunoId)).isFalse();
    }

    @Test
    void devolveOsAlunosQueEsteProfessorAvalia() {
        when(turmaFacade.listarAlunosDoProfessor(professorId)).thenReturn(List.of(alunoId));

        assertThat(verificacao.alunosQueEsteProfessorAvalia(professorId)).containsExactly(alunoId);
    }
}

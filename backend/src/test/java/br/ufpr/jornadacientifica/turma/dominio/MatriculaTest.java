package br.ufpr.jornadacientifica.turma.dominio;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * A matricula nasce ativa, e desmatricular NAO a apaga — vira INATIVA. E o mesmo
 * espirito da regra 2: o vinculo que existiu continua legivel depois.
 */
class MatriculaTest {

    private final UUID turmaId = UUID.randomUUID();
    private final UUID alunoId = UUID.randomUUID();

    @Test
    void matriculaNasceAtiva() {
        Matricula matricula = new Matricula(turmaId, alunoId);

        assertThat(matricula.estaAtiva()).isTrue();
        assertThat(matricula.getEstado()).isEqualTo(EstadoMatricula.ATIVA);
    }

    @Test
    void desativarLevaParaInativaSemPerderOsDados() {
        Matricula matricula = new Matricula(turmaId, alunoId);

        matricula.desativar();

        assertThat(matricula.estaAtiva()).isFalse();
        assertThat(matricula.getEstado()).isEqualTo(EstadoMatricula.INATIVA);
        assertThat(matricula.getTurmaId()).isEqualTo(turmaId);
        assertThat(matricula.getAlunoId()).isEqualTo(alunoId);
    }

    /**
     * matriculadoEm marca a PRIMEIRA entrada do aluno na turma e nao e reescrito ao
     * reativar. Quem quiser a data da volta olha atualizadaEm.
     */
    @Test
    void reativarNaoReescreveADataDaPrimeiraMatricula() {
        Matricula matricula = new Matricula(turmaId, alunoId);
        java.time.Instant primeiraEntrada = matricula.getMatriculadoEm();

        matricula.desativar();
        matricula.reativar();

        assertThat(matricula.estaAtiva()).isTrue();
        assertThat(matricula.getMatriculadoEm()).isEqualTo(primeiraEntrada);
        assertThat(matricula.getAtualizadaEm()).isAfterOrEqualTo(primeiraEntrada);
    }
}

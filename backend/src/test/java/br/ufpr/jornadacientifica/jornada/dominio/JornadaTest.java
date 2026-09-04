package br.ufpr.jornadacientifica.jornada.dominio;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Os testes de acumulo de XP que moravam aqui foram para
 * {@code gamificacao.dominio.PontuacaoTest}: desde a migration V13 a Jornada nao
 * guarda XP (ADR-005).
 */
class JornadaTest {

    @Test
    void deveCriarJornadaComDataDeInicioPreenchida() {
        UUID alunoId = UUID.randomUUID();

        Jornada jornada = new Jornada(alunoId);

        assertThat(jornada.getId()).isNotNull();
        assertThat(jornada.getAlunoId()).isEqualTo(alunoId);
        assertThat(jornada.getIniciadaEm()).isNotNull();
    }

    @Test
    void naoDevePermitirCriarJornadaSemAlunoId() {
        assertThatThrownBy(() -> new Jornada(null))
                .isInstanceOf(NullPointerException.class);
    }
}

package br.ufpr.jornadacientifica.jornada.dominio;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JornadaTest {

    @Test
    void deveCriarJornadaComXpZeradoEDataDeInicioPreenchida() {
        UUID alunoId = UUID.randomUUID();

        Jornada jornada = new Jornada(alunoId);

        assertThat(jornada.getId()).isNotNull();
        assertThat(jornada.getAlunoId()).isEqualTo(alunoId);
        assertThat(jornada.getXpTotal()).isZero();
        assertThat(jornada.getIniciadaEm()).isNotNull();
    }

    @Test
    void naoDevePermitirCriarJornadaSemAlunoId() {
        assertThatThrownBy(() -> new Jornada(null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void deveAcumularXpAoCreditarVariasVezes() {
        Jornada jornada = new Jornada(UUID.randomUUID());

        jornada.creditarXp(20);
        jornada.creditarXp(30);

        assertThat(jornada.getXpTotal()).isEqualTo(50);
    }

    @Test
    void naoDevePermitirCreditarXpNegativo() {
        Jornada jornada = new Jornada(UUID.randomUUID());

        assertThatThrownBy(() -> jornada.creditarXp(-10))
                .isInstanceOf(IllegalArgumentException.class);
    }
}

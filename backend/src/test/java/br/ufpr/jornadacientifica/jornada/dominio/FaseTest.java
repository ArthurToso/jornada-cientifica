package br.ufpr.jornadacientifica.jornada.dominio;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FaseTest {

    @Test
    void deveCriarFaseComIdGeradoEDataDeCriacaoPreenchida() {
        Fase fase = new Fase(1, "Aprendiz de Titulo", "Descricao da fase", 30, 50);

        assertThat(fase.getId()).isNotNull();
        assertThat(fase.getOrdem()).isEqualTo(1);
        assertThat(fase.getNome()).isEqualTo("Aprendiz de Titulo");
        assertThat(fase.getDescricao()).isEqualTo("Descricao da fase");
        assertThat(fase.getTempoEstimadoMinutos()).isEqualTo(30);
        assertThat(fase.getXpConclusao()).isEqualTo(50);
        assertThat(fase.getCriadoEm()).isNotNull();
    }

    @Test
    void naoDevePermitirCriarFaseSemNome() {
        assertThatThrownBy(() -> new Fase(1, null, "Descricao", 30, 50))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void naoDevePermitirCriarFaseSemDescricao() {
        assertThatThrownBy(() -> new Fase(1, "Nome", null, 30, 50))
                .isInstanceOf(NullPointerException.class);
    }
}

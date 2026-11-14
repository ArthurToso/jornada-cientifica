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

    // --- RF90: o professor troca o nome da fase ------------------------------

    @Test
    void renomearTrocaONomeSemOsEspacosDasPontas() {
        Fase fase = new Fase(1, "Aprendiz de Titulo", "Descricao", 30, 50);

        fase.renomear("  Primeiros passos  ");

        assertThat(fase.getNome()).isEqualTo("Primeiros passos");
    }

    @Test
    void renomearRecusaNomeEmBranco() {
        Fase fase = new Fase(1, "Aprendiz de Titulo", "Descricao", 30, 50);

        assertThatThrownBy(() -> fase.renomear("   ")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> fase.renomear(null)).isInstanceOf(IllegalArgumentException.class);
        assertThat(fase.getNome()).isEqualTo("Aprendiz de Titulo");
    }

    @Test
    void renomearAceita150CaracteresERecusa151() {
        Fase fase = new Fase(1, "Aprendiz de Titulo", "Descricao", 30, 50);

        fase.renomear("a".repeat(150));
        assertThat(fase.getNome()).hasSize(150);

        assertThatThrownBy(() -> fase.renomear("a".repeat(151))).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void oLimiteContaONomeJaSemOsEspacos() {
        Fase fase = new Fase(1, "Aprendiz de Titulo", "Descricao", 30, 50);

        fase.renomear(" " + "a".repeat(150) + " ");

        assertThat(fase.getNome()).hasSize(150);
    }
}

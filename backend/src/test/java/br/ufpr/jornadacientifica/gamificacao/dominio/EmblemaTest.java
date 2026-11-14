package br.ufpr.jornadacientifica.gamificacao.dominio;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** RF90: o professor troca o nome da medalha; o resto do emblema nao muda. */
class EmblemaTest {

    private Emblema emblema() {
        return new Emblema("APRENDIZ_DE_TITULO", "Aprendiz de Título", "Concluiu a Fase 1.", "1", 1, 1);
    }

    @Test
    void renomearTrocaSoONome() {
        Emblema emblema = emblema();

        emblema.renomear("  Primeiro título  ");

        assertThat(emblema.getNome()).isEqualTo("Primeiro título");
        assertThat(emblema.getCodigo()).isEqualTo("APRENDIZ_DE_TITULO");
        assertThat(emblema.getCriterioFaseOrdem()).isEqualTo(1);
    }

    @Test
    void renomearRecusaNomeEmBranco() {
        Emblema emblema = emblema();

        assertThatThrownBy(() -> emblema.renomear(" ")).isInstanceOf(IllegalArgumentException.class);
        assertThat(emblema.getNome()).isEqualTo("Aprendiz de Título");
    }

    @Test
    void renomearAceita150CaracteresERecusa151() {
        Emblema emblema = emblema();

        emblema.renomear("a".repeat(150));
        assertThat(emblema.getNome()).hasSize(150);

        assertThatThrownBy(() -> emblema.renomear("a".repeat(151))).isInstanceOf(IllegalArgumentException.class);
    }
}

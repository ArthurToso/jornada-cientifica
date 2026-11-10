package br.ufpr.jornadacientifica.gamificacao.dominio;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** O trecho da frase da jornada (RF89): obrigatorio, sem espacos nas pontas, ate 40 caracteres. */
class TrechoDaFraseTest {

    private final UUID faseId = UUID.randomUUID();

    @Test
    void guardaOTextoSemOsEspacosDasPontas() {
        TrechoDaFrase trecho = new TrechoDaFrase(faseId, "  A ciência  ");

        assertThat(trecho.getTexto()).isEqualTo("A ciência");
        assertThat(trecho.getFaseId()).isEqualTo(faseId);
    }

    @Test
    void aceitaExatamenteQuarentaCaracteres() {
        String quarenta = "a".repeat(40);

        TrechoDaFrase trecho = new TrechoDaFrase(faseId, quarenta);

        assertThat(trecho.getTexto()).hasSize(40);
    }

    @Test
    void recusaMaisDeQuarentaCaracteres() {
        String quarentaEUm = "a".repeat(41);

        assertThatThrownBy(() -> new TrechoDaFrase(faseId, quarentaEUm))
                .isInstanceOf(IllegalArgumentException.class);
    }

    /** O limite conta depois do trim: os espacos sobrando nao gastam o limite. */
    @Test
    void espacosDasPontasNaoContamNoLimite() {
        String comEspacos = "  " + "a".repeat(40) + "  ";

        TrechoDaFrase trecho = new TrechoDaFrase(faseId, comEspacos);

        assertThat(trecho.getTexto()).hasSize(40);
    }

    @Test
    void recusaTextoEmBranco() {
        assertThatThrownBy(() -> new TrechoDaFrase(faseId, "   "))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new TrechoDaFrase(faseId, null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void trocarTextoValidaDoMesmoJeito() {
        TrechoDaFrase trecho = new TrechoDaFrase(faseId, "Grandes");

        trecho.trocarTexto(" Enormes ");

        assertThat(trecho.getTexto()).isEqualTo("Enormes");
        assertThatThrownBy(() -> trecho.trocarTexto(""))
                .isInstanceOf(IllegalArgumentException.class);
        assertThat(trecho.getTexto()).isEqualTo("Enormes");
    }
}

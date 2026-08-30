package br.ufpr.jornadacientifica.jornada.dominio;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OrientacaoTest {

    private final UUID faseId = UUID.randomUUID();

    @Test
    void deveCriarOrientacaoSemAnexoComPublicadaEAtualizadaIguais() {
        Orientacao orientacao = new Orientacao(faseId, "Texto inicial da orientacao.");

        assertThat(orientacao.getId()).isNotNull();
        assertThat(orientacao.getFaseId()).isEqualTo(faseId);
        assertThat(orientacao.getTexto()).isEqualTo("Texto inicial da orientacao.");
        assertThat(orientacao.getPublicadaEm()).isEqualTo(orientacao.getAtualizadaEm());
    }

    @Test
    void naoDevePermitirCriarOrientacaoSemFaseIdOuTexto() {
        assertThatThrownBy(() -> new Orientacao(null, "Texto"))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new Orientacao(faseId, null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void atualizarTextoDeveTrocarTextoSemAlterarPublicadaEm() {
        Orientacao orientacao = new Orientacao(faseId, "Texto inicial.");
        Instant publicadaEmOriginal = orientacao.getPublicadaEm();

        orientacao.atualizarTexto("Texto revisado.");

        assertThat(orientacao.getTexto()).isEqualTo("Texto revisado.");
        assertThat(orientacao.getPublicadaEm()).isEqualTo(publicadaEmOriginal);
    }

    /**
     * Desde a V8 os anexos moram em AnexoDaOrientacao, nao mais numa coluna daqui. O
     * que sobrou na entidade e so a marca de que os anexos mudaram, para a tela poder
     * mostrar "ultima atualizacao" mesmo quando o texto nao foi tocado.
     */
    @Test
    void registrarMudancaDeAnexosDeveAtualizarSemMexerNoTexto() {
        Orientacao orientacao = new Orientacao(faseId, "Texto.");
        Instant publicadaEmOriginal = orientacao.getPublicadaEm();

        orientacao.registrarMudancaDeAnexos();

        assertThat(orientacao.getTexto()).isEqualTo("Texto.");
        assertThat(orientacao.getPublicadaEm()).isEqualTo(publicadaEmOriginal);
        assertThat(orientacao.getAtualizadaEm()).isAfterOrEqualTo(publicadaEmOriginal);
    }
}

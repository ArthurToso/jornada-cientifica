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
        assertThat(orientacao.getAnexoArquivoId()).isNull();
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

    @Test
    void anexarDeveGuardarOIdDoArquivo() {
        Orientacao orientacao = new Orientacao(faseId, "Texto.");
        UUID arquivoId = UUID.randomUUID();

        orientacao.anexar(arquivoId);

        assertThat(orientacao.getAnexoArquivoId()).isEqualTo(arquivoId);
    }

    @Test
    void removerAnexoDeveLimparOAnexo() {
        Orientacao orientacao = new Orientacao(faseId, "Texto.");
        orientacao.anexar(UUID.randomUUID());

        orientacao.removerAnexo();

        assertThat(orientacao.getAnexoArquivoId()).isNull();
    }
}

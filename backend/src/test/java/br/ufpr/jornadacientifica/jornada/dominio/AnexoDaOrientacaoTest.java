package br.ufpr.jornadacientifica.jornada.dominio;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AnexoDaOrientacaoTest {

    private final UUID orientacaoId = UUID.randomUUID();
    private final UUID arquivoId = UUID.randomUUID();

    @Test
    void deveGuardarOVinculoEntreOrientacaoEArquivo() {
        AnexoDaOrientacao anexo = new AnexoDaOrientacao(orientacaoId, arquivoId, 1);

        assertThat(anexo.getId()).isNotNull();
        assertThat(anexo.getOrientacaoId()).isEqualTo(orientacaoId);
        assertThat(anexo.getArquivoId()).isEqualTo(arquivoId);
        assertThat(anexo.getOrdem()).isEqualTo(1);
        assertThat(anexo.getAnexadoEm()).isNotNull();
    }

    @Test
    void naoDevePermitirAnexoSemOrientacaoOuSemArquivo() {
        assertThatThrownBy(() -> new AnexoDaOrientacao(null, arquivoId, 1))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new AnexoDaOrientacao(orientacaoId, null, 1))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void cadaAnexoDeveTerIdentidadePropria() {
        AnexoDaOrientacao primeiro = new AnexoDaOrientacao(orientacaoId, arquivoId, 1);
        AnexoDaOrientacao segundo = new AnexoDaOrientacao(orientacaoId, UUID.randomUUID(), 2);

        assertThat(primeiro.getId()).isNotEqualTo(segundo.getId());
    }
}

package br.ufpr.jornadacientifica.submissao.dominio;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SubmissaoTest {

    private final UUID jornadaId = UUID.randomUUID();
    private final UUID etapaId = UUID.randomUUID();
    private final UUID alunoId = UUID.randomUUID();

    @Test
    void deveCriarSubmissaoComTamanhoCaracteresCalculadoAutomaticamente() {
        Submissao submissao = new Submissao(jornadaId, etapaId, 1, "Meu Titulo", alunoId);

        assertThat(submissao.getId()).isNotNull();
        assertThat(submissao.getJornadaId()).isEqualTo(jornadaId);
        assertThat(submissao.getEtapaId()).isEqualTo(etapaId);
        assertThat(submissao.getNumeroVersao()).isEqualTo(1);
        assertThat(submissao.getConteudo()).isEqualTo("Meu Titulo");
        assertThat(submissao.getTamanhoCaracteres()).isEqualTo("Meu Titulo".length());
        assertThat(submissao.getEnviadaEm()).isNotNull();
        assertThat(submissao.getEnviadaPor()).isEqualTo(alunoId);
    }

    @Test
    void naoDevePermitirCriarSubmissaoSemCamposObrigatorios() {
        assertThatThrownBy(() -> new Submissao(null, etapaId, 1, "Titulo", alunoId))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new Submissao(jornadaId, null, 1, "Titulo", alunoId))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new Submissao(jornadaId, etapaId, 1, null, alunoId))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new Submissao(jornadaId, etapaId, 1, "Titulo", null))
                .isInstanceOf(NullPointerException.class);
    }
}

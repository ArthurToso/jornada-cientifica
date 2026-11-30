package br.ufpr.jornadacientifica.jornada.dominio;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EtapaTest {

    private final UUID faseId = UUID.randomUUID();

    @Test
    void deveCriarEtapaComIdGeradoEDataDeCriacaoPreenchida() {
        Etapa etapa = new Etapa(
                faseId, 1, "Titulo do Artigo", "Escreva o titulo.", "Seja especifico.",
                TipoProducao.TEXTO_CURTO, 10, 200, 20);

        assertThat(etapa.getId()).isNotNull();
        assertThat(etapa.getFaseId()).isEqualTo(faseId);
        assertThat(etapa.getOrdem()).isEqualTo(1);
        assertThat(etapa.getNome()).isEqualTo("Titulo do Artigo");
        assertThat(etapa.getEnunciado()).isEqualTo("Escreva o titulo.");
        assertThat(etapa.getDicas()).isEqualTo("Seja especifico.");
        assertThat(etapa.getTipoProducao()).isEqualTo(TipoProducao.TEXTO_CURTO);
        assertThat(etapa.getTamanhoMinimo()).isEqualTo(10);
        assertThat(etapa.getTamanhoMaximo()).isEqualTo(200);
        assertThat(etapa.getXpConclusao()).isEqualTo(20);
        assertThat(etapa.getCriadoEm()).isNotNull();
    }

    @Test
    void devePermitirCriarEtapaSemDicasESemTamanhos() {
        Etapa etapa = new Etapa(
                faseId, 1, "Titulo do Artigo", "Escreva o titulo.", null,
                TipoProducao.TEXTO_CURTO, null, null, 20);

        assertThat(etapa.getDicas()).isNull();
        assertThat(etapa.getTamanhoMinimo()).isNull();
        assertThat(etapa.getTamanhoMaximo()).isNull();
    }

    @Test
    void naoDevePermitirCriarEtapaSemFaseId() {
        assertThatThrownBy(() -> new Etapa(
                null, 1, "Titulo do Artigo", "Escreva o titulo.", null,
                TipoProducao.TEXTO_CURTO, 10, 200, 20))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void naoDevePermitirCriarEtapaSemTipoProducao() {
        assertThatThrownBy(() -> new Etapa(
                faseId, 1, "Titulo do Artigo", "Escreva o titulo.", null,
                null, 10, 200, 20))
                .isInstanceOf(NullPointerException.class);
    }

    // --- RF90: o professor troca o nome da etapa -----------------------------

    @Test
    void renomearTrocaONomeDaEtapa() {
        Etapa etapa = new Etapa(faseId, 1, "Titulo do Artigo", "Escreva.", null, TipoProducao.TEXTO_CURTO, 10, 200, 20);

        etapa.renomear(" Título ");

        assertThat(etapa.getNome()).isEqualTo("Título");
    }

    @Test
    void renomearRecusaNomeEmBrancoOuLongoDemais() {
        Etapa etapa = new Etapa(faseId, 1, "Titulo do Artigo", "Escreva.", null, TipoProducao.TEXTO_CURTO, 10, 200, 20);

        assertThatThrownBy(() -> etapa.renomear("")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> etapa.renomear("a".repeat(151))).isInstanceOf(IllegalArgumentException.class);
        assertThat(etapa.getNome()).isEqualTo("Titulo do Artigo");
    }

    // --- JC0134: o professor escreve as dicas da etapa -------------------------

    @Test
    void alterarDicasTrocaODaEtapaSemOsEspacosDasPontas() {
        Etapa etapa = new Etapa(faseId, 1, "Metodologia", "Escreva.", null, TipoProducao.TEXTO_RICO, 1500, 10000, 50);

        etapa.alterarDicas("  Descreva o método passo a passo.  ");

        assertThat(etapa.getDicas()).isEqualTo("Descreva o método passo a passo.");
    }

    @Test
    void alterarDicasEmBrancoDeixaAEtapaSemDicas() {
        Etapa etapa = new Etapa(faseId, 1, "Titulo", "Escreva.", "Seja especifico.", TipoProducao.TEXTO_RICO, 10, 200, 20);

        etapa.alterarDicas("   ");
        assertThat(etapa.getDicas()).isNull();

        etapa.alterarDicas("Outra dica.");
        etapa.alterarDicas(null);
        assertThat(etapa.getDicas()).isNull();
    }

    @Test
    void alterarDicasRecusaTextoAcimaDoLimiteEMantemODeAntes() {
        Etapa etapa = new Etapa(faseId, 1, "Titulo", "Escreva.", "Seja especifico.", TipoProducao.TEXTO_RICO, 10, 200, 20);

        assertThatThrownBy(() -> etapa.alterarDicas("a".repeat(Etapa.TAMANHO_MAXIMO_DAS_DICAS + 1)))
                .isInstanceOf(IllegalArgumentException.class);
        assertThat(etapa.getDicas()).isEqualTo("Seja especifico.");
    }

    @Test
    void alterarDicasAceitaExatamenteOLimite() {
        Etapa etapa = new Etapa(faseId, 1, "Titulo", "Escreva.", null, TipoProducao.TEXTO_RICO, 10, 200, 20);

        etapa.alterarDicas("a".repeat(Etapa.TAMANHO_MAXIMO_DAS_DICAS));

        assertThat(etapa.getDicas()).hasSize(Etapa.TAMANHO_MAXIMO_DAS_DICAS);
    }
}

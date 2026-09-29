package br.ufpr.jornadacientifica.jornada.infra;

import br.ufpr.jornadacientifica.jornada.dominio.Etapa;
import br.ufpr.jornadacientifica.jornada.dominio.Fase;
import br.ufpr.jornadacientifica.jornada.dominio.TipoProducao;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.boot.DefaultApplicationArguments;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * O catalogo semeado das Fases 3 a 5 (JC0037, JC0038, JC0039): Metodologia, Resultados,
 * Resumo e Conclusao nascem com o formato e os limites decididos na orientacao, e rodar o
 * seed de novo nao as duplica — o seed roda a cada subida do backend no perfil local.
 */
class SeedCatalogoLocalTest {

    private final FaseRepository faseRepository = mock(FaseRepository.class);
    private final EtapaRepository etapaRepository = mock(EtapaRepository.class);

    private final SeedCatalogoLocal seed = new SeedCatalogoLocal(faseRepository, etapaRepository);

    @Test
    void deveCriarAEtapaMetodologiaNaFase3() {
        Fase fase3 = faseComOrdem(3);
        prepararCatalogoSemEtapas(fase3);

        seed.run(new DefaultApplicationArguments());

        conferirEtapaDeTextoRicoUnica(etapaSalvaNaFase(fase3.getId()), "Metodologia");
    }

    @Test
    void deveCriarAEtapaResultadosNaFase4() {
        Fase fase4 = faseComOrdem(4);
        prepararCatalogoSemEtapas(fase4);

        seed.run(new DefaultApplicationArguments());

        conferirEtapaDeTextoRicoUnica(etapaSalvaNaFase(fase4.getId()), "Resultados");
    }

    @Test
    void naoDeveDuplicarAMetodologiaQuandoOSeedRodaDeNovo() {
        Fase fase3 = faseComOrdem(3);
        prepararCatalogoSemEtapas(fase3);
        Etapa jaExistente = new Etapa(
                fase3.getId(), 1, "Metodologia", "Enunciado.", null, TipoProducao.TEXTO_RICO, 1500, 10000, 60);
        when(etapaRepository.findByFaseIdOrderByOrdem(fase3.getId())).thenReturn(List.of(jaExistente));

        seed.run(new DefaultApplicationArguments());

        assertThat(etapasSalvasNaFase(fase3.getId())).isEmpty();
    }

    @Test
    void naoDeveDuplicarOsResultadosQuandoOSeedRodaDeNovo() {
        Fase fase4 = faseComOrdem(4);
        prepararCatalogoSemEtapas(fase4);
        Etapa jaExistente = new Etapa(
                fase4.getId(), 1, "Resultados", "Enunciado.", null, TipoProducao.TEXTO_RICO, 1500, 10000, 60);
        when(etapaRepository.findByFaseIdOrderByOrdem(fase4.getId())).thenReturn(List.of(jaExistente));

        seed.run(new DefaultApplicationArguments());

        assertThat(etapasSalvasNaFase(fase4.getId())).isEmpty();
    }

    @Test
    void deveCriarResumoEConclusaoNaFase5NaOrdem() {
        Fase fase5 = faseComOrdem(5);
        prepararCatalogoSemEtapas(fase5);

        seed.run(new DefaultApplicationArguments());

        List<Etapa> etapas = etapasSalvasNaFase(fase5.getId());
        assertThat(etapas).hasSize(4);
        conferirTextoRico(etapas.get(0), 1, "Resumo", 500, 1500);
        conferirTextoRico(etapas.get(1), 2, "Conclusão", 1000, 6000);
        assertThat(etapas.get(2).getNome()).isEqualTo("Palavras-chave");
        assertThat(etapas.get(2).getTipoProducao()).isEqualTo(TipoProducao.TEXTO_CURTO);
        assertThat(etapas.get(3).getOrdem()).isEqualTo(4);
        assertThat(etapas.get(3).getNome()).isEqualTo("Edição final do artigo");
        assertThat(etapas.get(3).getTipoProducao()).isEqualTo(TipoProducao.TEXTO_RICO);
        assertThat(etapas.get(3).getTamanhoMinimo()).isEqualTo(3000);
        assertThat(etapas.get(3).getTamanhoMaximo()).isEqualTo(50000);
    }

    @Test
    void naoDeveDuplicarResumoNemConclusaoQuandoOSeedRodaDeNovo() {
        Fase fase5 = faseComOrdem(5);
        prepararCatalogoSemEtapas(fase5);
        Etapa resumo = new Etapa(
                fase5.getId(), 1, "Resumo", "Enunciado.", null, TipoProducao.TEXTO_RICO, 500, 1500, 60);
        Etapa conclusao = new Etapa(
                fase5.getId(), 2, "Conclusão", "Enunciado.", null, TipoProducao.TEXTO_RICO, 1000, 6000, 60);
        Etapa palavrasChave = new Etapa(
                fase5.getId(), 3, "Palavras-chave", "Enunciado.", null, TipoProducao.TEXTO_CURTO, 10, 300, 20);
        Etapa edicaoFinal = new Etapa(
                fase5.getId(), 4, "Edição final do artigo", "Enunciado.", null, TipoProducao.TEXTO_RICO, 3000, 50000, 80);
        when(etapaRepository.findByFaseIdOrderByOrdem(fase5.getId()))
                .thenReturn(List.of(resumo, conclusao, palavrasChave, edicaoFinal));

        seed.run(new DefaultApplicationArguments());

        assertThat(etapasSalvasNaFase(fase5.getId())).isEmpty();
    }

    /** Toda fase "ja existe" (a do teste e as outras) e nenhuma tem etapa ainda. */
    private void prepararCatalogoSemEtapas(Fase faseDoTeste) {
        when(faseRepository.findByOrdem(anyInt())).thenAnswer(chamada -> {
            int ordem = chamada.getArgument(0);
            if (ordem == faseDoTeste.getOrdem()) {
                return Optional.of(faseDoTeste);
            }
            return Optional.of(faseComOrdem(ordem));
        });
        when(etapaRepository.findByFaseIdOrderByOrdem(any(UUID.class))).thenReturn(List.of());
        when(etapaRepository.save(any(Etapa.class))).thenAnswer(chamada -> chamada.getArgument(0));
    }

    /** Formato decidido na orientacao de 21/09/2026 para as fases 3 e 4. */
    private void conferirEtapaDeTextoRicoUnica(Etapa etapa, String nome) {
        conferirTextoRico(etapa, 1, nome, 1500, 10000);
    }

    private void conferirTextoRico(Etapa etapa, int ordem, String nome, int minimo, int maximo) {
        assertThat(etapa.getNome()).isEqualTo(nome);
        assertThat(etapa.getOrdem()).isEqualTo(ordem);
        assertThat(etapa.getTipoProducao()).isEqualTo(TipoProducao.TEXTO_RICO);
        assertThat(etapa.getTamanhoMinimo()).isEqualTo(minimo);
        assertThat(etapa.getTamanhoMaximo()).isEqualTo(maximo);
        assertThat(etapa.getDicas()).isNull();
    }

    private Fase faseComOrdem(int ordem) {
        return new Fase(ordem, "Fase " + ordem, "Descrição.", 60, 100);
    }

    private Etapa etapaSalvaNaFase(UUID faseId) {
        List<Etapa> salvas = etapasSalvasNaFase(faseId);
        assertThat(salvas).hasSize(1);
        return salvas.get(0);
    }

    private List<Etapa> etapasSalvasNaFase(UUID faseId) {
        ArgumentCaptor<Etapa> captor = ArgumentCaptor.forClass(Etapa.class);
        verify(etapaRepository, atLeastOnce()).save(captor.capture());
        List<Etapa> daFase = new ArrayList<>();
        for (Etapa etapa : captor.getAllValues()) {
            if (etapa.getFaseId().equals(faseId)) {
                daFase.add(etapa);
            }
        }
        return daFase;
    }
}

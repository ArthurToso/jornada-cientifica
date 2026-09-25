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
 * O catalogo semeado das Fases 3 e 4 (JC0037, JC0038): as etapas Metodologia e
 * Resultados nascem com o formato e os limites decididos na orientacao, e rodar o seed de
 * novo nao as duplica — o seed roda a cada subida do backend no perfil local.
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
        assertThat(etapa.getNome()).isEqualTo(nome);
        assertThat(etapa.getOrdem()).isEqualTo(1);
        assertThat(etapa.getTipoProducao()).isEqualTo(TipoProducao.TEXTO_RICO);
        assertThat(etapa.getTamanhoMinimo()).isEqualTo(1500);
        assertThat(etapa.getTamanhoMaximo()).isEqualTo(10000);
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

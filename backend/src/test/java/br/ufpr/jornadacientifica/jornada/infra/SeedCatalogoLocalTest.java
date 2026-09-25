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
 * O catalogo semeado da Fase 3 (JC0037): a etapa Metodologia nasce com o formato e os
 * limites decididos na orientacao, e rodar o seed de novo nao a duplica — o seed roda a
 * cada subida do backend no perfil local.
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

        Etapa metodologia = etapaSalvaNaFase(fase3.getId());
        assertThat(metodologia.getNome()).isEqualTo("Metodologia");
        assertThat(metodologia.getOrdem()).isEqualTo(1);
        assertThat(metodologia.getTipoProducao()).isEqualTo(TipoProducao.TEXTO_RICO);
        assertThat(metodologia.getTamanhoMinimo()).isEqualTo(1500);
        assertThat(metodologia.getTamanhoMaximo()).isEqualTo(10000);
        assertThat(metodologia.getDicas()).isNull();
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

    /** Toda fase "ja existe" (a da ordem 3 e a do teste) e nenhuma tem etapa ainda. */
    private void prepararCatalogoSemEtapas(Fase fase3) {
        when(faseRepository.findByOrdem(anyInt())).thenAnswer(chamada -> {
            int ordem = chamada.getArgument(0);
            if (ordem == 3) {
                return Optional.of(fase3);
            }
            return Optional.of(faseComOrdem(ordem));
        });
        when(etapaRepository.findByFaseIdOrderByOrdem(any(UUID.class))).thenReturn(List.of());
        when(etapaRepository.save(any(Etapa.class))).thenAnswer(chamada -> chamada.getArgument(0));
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

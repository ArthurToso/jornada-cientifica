package br.ufpr.jornadacientifica.gamificacao.aplicacao;

import br.ufpr.jornadacientifica.gamificacao.dominio.Emblema;
import br.ufpr.jornadacientifica.gamificacao.dominio.EmblemaConquistado;
import br.ufpr.jornadacientifica.gamificacao.infra.EmblemaConquistadoRepository;
import br.ufpr.jornadacientifica.gamificacao.infra.EmblemaRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ConcessaoDeEmblemaServiceTest {

    private final EmblemaRepository emblemaRepository = mock(EmblemaRepository.class);
    private final EmblemaConquistadoRepository emblemaConquistadoRepository =
            mock(EmblemaConquistadoRepository.class);

    private final ConcessaoDeEmblemaService concessaoDeEmblemaService =
            new ConcessaoDeEmblemaService(emblemaRepository, emblemaConquistadoRepository);

    private final UUID jornadaId = UUID.randomUUID();
    private final Emblema emblemaDaFase1 = new Emblema(
            "APRENDIZ_DE_TITULO", "Aprendiz de Título", "Concluiu a Fase 1.", "🏅", 1, 1);

    @Test
    void deveConcederOEmblemaDaFaseConcluida() {
        when(emblemaRepository.findByCriterioFaseOrdem(1)).thenReturn(Optional.of(emblemaDaFase1));
        when(emblemaConquistadoRepository.existsByJornadaIdAndEmblemaId(jornadaId, emblemaDaFase1.getId()))
                .thenReturn(false);

        boolean concedeu = concessaoDeEmblemaService.concederPelaFase(jornadaId, 1);

        assertThat(concedeu).isTrue();

        ArgumentCaptor<EmblemaConquistado> captor = ArgumentCaptor.forClass(EmblemaConquistado.class);
        verify(emblemaConquistadoRepository).save(captor.capture());
        assertThat(captor.getValue().getEmblemaId()).isEqualTo(emblemaDaFase1.getId());
        assertThat(captor.getValue().getJornadaId()).isEqualTo(jornadaId);
    }

    /**
     * Mesma logica do XP: o aluno reabriu uma etapa da fase, o professor aprovou de
     * novo, a fase fechou outra vez e o evento chegou pela segunda vez.
     */
    @Test
    void naoDeveConcederOMesmoEmblemaDuasVezes() {
        when(emblemaRepository.findByCriterioFaseOrdem(1)).thenReturn(Optional.of(emblemaDaFase1));
        when(emblemaConquistadoRepository.existsByJornadaIdAndEmblemaId(jornadaId, emblemaDaFase1.getId()))
                .thenReturn(true);

        boolean concedeu = concessaoDeEmblemaService.concederPelaFase(jornadaId, 1);

        assertThat(concedeu).isFalse();
        verify(emblemaConquistadoRepository, never()).save(any(EmblemaConquistado.class));
    }

    @Test
    void naoDeveFalharQuandoAFaseNaoTemEmblemaCadastrado() {
        when(emblemaRepository.findByCriterioFaseOrdem(9)).thenReturn(Optional.empty());

        boolean concedeu = concessaoDeEmblemaService.concederPelaFase(jornadaId, 9);

        assertThat(concedeu).isFalse();
        verify(emblemaConquistadoRepository, never()).save(any(EmblemaConquistado.class));
    }
}

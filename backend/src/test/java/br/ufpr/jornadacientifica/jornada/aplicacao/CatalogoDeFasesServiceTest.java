package br.ufpr.jornadacientifica.jornada.aplicacao;

import br.ufpr.jornadacientifica.jornada.api.FaseApresentadaDTO;
import br.ufpr.jornadacientifica.jornada.dominio.Etapa;
import br.ufpr.jornadacientifica.jornada.dominio.Fase;
import br.ufpr.jornadacientifica.jornada.dominio.TipoProducao;
import br.ufpr.jornadacientifica.jornada.infra.EtapaRepository;
import br.ufpr.jornadacientifica.jornada.infra.FaseRepository;
import br.ufpr.jornadacientifica.jornada.infra.OrientacaoRepository;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * A apresentacao publica das fases: a ordem vem do banco e cada fase leva so os nomes
 * das proprias etapas, tambem na ordem.
 */
class CatalogoDeFasesServiceTest {

    private final FaseRepository faseRepository = mock(FaseRepository.class);
    private final EtapaRepository etapaRepository = mock(EtapaRepository.class);

    private final CatalogoDeFasesService catalogoDeFasesService = new CatalogoDeFasesService(
            faseRepository, etapaRepository, mock(OrientacaoRepository.class), mock(OrientacaoService.class));

    @Test
    void deveApresentarCadaFaseComOsNomesDasSuasEtapas() {
        Fase titulo = new Fase(1, "Aprendiz de Título", "Descrição.", 30, 50);
        Fase introducao = new Fase(2, "Especialista em Introdução", "Descrição.", 180, 120);
        when(faseRepository.findAllByOrderByOrdem()).thenReturn(List.of(titulo, introducao));
        when(etapaRepository.findByFaseIdOrderByOrdem(titulo.getId()))
                .thenReturn(List.of(etapa(titulo, 1, "Título")));
        when(etapaRepository.findByFaseIdOrderByOrdem(introducao.getId()))
                .thenReturn(List.of(etapa(introducao, 1, "Artigos de Referência"), etapa(introducao, 2, "Introdução")));

        List<FaseApresentadaDTO> fases = catalogoDeFasesService.listarParaApresentacao();

        assertThat(fases).extracting(FaseApresentadaDTO::nome)
                .containsExactly("Aprendiz de Título", "Especialista em Introdução");
        assertThat(fases.get(0).etapas()).containsExactly("Título");
        assertThat(fases.get(1).etapas()).containsExactly("Artigos de Referência", "Introdução");
    }

    @Test
    void faseSemEtapaCadastradaApareceComListaVazia() {
        Fase metodologia = new Fase(3, "Arquiteto de Metodologia", "Descrição.", 60, 100);
        when(faseRepository.findAllByOrderByOrdem()).thenReturn(List.of(metodologia));
        when(etapaRepository.findByFaseIdOrderByOrdem(metodologia.getId())).thenReturn(List.of());

        List<FaseApresentadaDTO> fases = catalogoDeFasesService.listarParaApresentacao();

        assertThat(fases.get(0).etapas()).isEmpty();
    }

    private Etapa etapa(Fase fase, int ordem, String nome) {
        return new Etapa(fase.getId(), ordem, nome, "Enunciado.", null, TipoProducao.TEXTO_CURTO, null, null, 10);
    }
}

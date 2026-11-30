package br.ufpr.jornadacientifica.jornada.aplicacao;

import br.ufpr.jornadacientifica.comum.excecao.RecursoNaoEncontradoException;
import br.ufpr.jornadacientifica.comum.excecao.RequisicaoInvalidaException;
import br.ufpr.jornadacientifica.jornada.api.DicasDaEtapaRequest;
import br.ufpr.jornadacientifica.jornada.api.EtapaDoCatalogoDTO;
import br.ufpr.jornadacientifica.jornada.api.FaseApresentadaDTO;
import br.ufpr.jornadacientifica.jornada.api.FaseParaProfessorDTO;
import br.ufpr.jornadacientifica.jornada.api.NomeDaEtapaRequest;
import br.ufpr.jornadacientifica.jornada.dominio.Etapa;
import br.ufpr.jornadacientifica.jornada.dominio.Fase;
import br.ufpr.jornadacientifica.jornada.dominio.TipoProducao;
import br.ufpr.jornadacientifica.jornada.infra.EtapaRepository;
import br.ufpr.jornadacientifica.jornada.infra.FaseRepository;
import br.ufpr.jornadacientifica.jornada.infra.OrientacaoRepository;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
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

    // --- RF90: o professor renomeia a fase e as etapas ------------------------

    @Test
    void renomearTrocaONomeDaFaseEDasEtapasQueVieram() {
        Fase fase = new Fase(2, "Especialista em Introdução", "Descrição.", 180, 120);
        Etapa artigos = etapa(fase, 1, "Artigos de Referência");
        Etapa introducao = etapa(fase, 2, "Introdução");
        when(faseRepository.findById(fase.getId())).thenReturn(Optional.of(fase));
        when(etapaRepository.findByFaseIdOrderByOrdem(fase.getId())).thenReturn(List.of(artigos, introducao));

        FaseParaProfessorDTO salvo = catalogoDeFasesService.renomear(
                fase.getId(), " Leitura e Introdução ", List.of(new NomeDaEtapaRequest(introducao.getId(), "Abertura")));

        assertThat(salvo.nome()).isEqualTo("Leitura e Introdução");
        assertThat(salvo.etapas()).extracting(EtapaDoCatalogoDTO::nome)
                .containsExactly("Artigos de Referência", "Abertura");
        assertThat(salvo.totalEtapas()).isEqualTo(2);
    }

    @Test
    void faseInexistenteDa404() {
        UUID faseId = UUID.randomUUID();
        when(faseRepository.findById(faseId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> catalogoDeFasesService.renomear(faseId, "Nome", List.of()))
                .isInstanceOf(RecursoNaoEncontradoException.class);
    }

    @Test
    void etapaDeOutraFaseERecusada() {
        Fase fase = new Fase(1, "Aprendiz de Título", "Descrição.", 30, 50);
        Fase outra = new Fase(2, "Especialista em Introdução", "Descrição.", 180, 120);
        when(faseRepository.findById(fase.getId())).thenReturn(Optional.of(fase));
        when(etapaRepository.findByFaseIdOrderByOrdem(fase.getId())).thenReturn(List.of(etapa(fase, 1, "Título")));
        Etapa intrusa = etapa(outra, 1, "Artigos de Referência");

        assertThatThrownBy(() -> catalogoDeFasesService.renomear(
                fase.getId(), "Nome", List.of(new NomeDaEtapaRequest(intrusa.getId(), "Outro"))))
                .isInstanceOf(RequisicaoInvalidaException.class);
        assertThat(intrusa.getNome()).isEqualTo("Artigos de Referência");
    }

    // --- JC0134: o professor escreve as dicas das etapas -----------------------

    @Test
    void alterarDicasTrocaSoAsEtapasQueVieram() {
        Fase fase = new Fase(2, "Especialista em Introdução", "Descrição.", 180, 120);
        Etapa artigos = etapa(fase, 1, "Artigos de Referência");
        Etapa introducao = etapa(fase, 2, "Introdução");
        artigos.alterarDicas("Prefira artigos recentes.");
        when(faseRepository.findById(fase.getId())).thenReturn(Optional.of(fase));
        when(etapaRepository.findByFaseIdOrderByOrdem(fase.getId())).thenReturn(List.of(artigos, introducao));

        FaseParaProfessorDTO salvo = catalogoDeFasesService.alterarDicas(
                fase.getId(), List.of(new DicasDaEtapaRequest(introducao.getId(), "Feche no objetivo.")));

        assertThat(salvo.etapas()).extracting(EtapaDoCatalogoDTO::dicas)
                .containsExactly("Prefira artigos recentes.", "Feche no objetivo.");
    }

    @Test
    void alterarDicasEmBrancoTiraAsDicasDaEtapa() {
        Fase fase = new Fase(1, "Aprendiz de Título", "Descrição.", 30, 50);
        Etapa titulo = etapa(fase, 1, "Título");
        titulo.alterarDicas("Dica provisória.");
        when(faseRepository.findById(fase.getId())).thenReturn(Optional.of(fase));
        when(etapaRepository.findByFaseIdOrderByOrdem(fase.getId())).thenReturn(List.of(titulo));

        FaseParaProfessorDTO salvo = catalogoDeFasesService.alterarDicas(
                fase.getId(), List.of(new DicasDaEtapaRequest(titulo.getId(), "")));

        assertThat(salvo.etapas().get(0).dicas()).isNull();
    }

    @Test
    void alterarDicasDeFaseInexistenteDa404() {
        UUID faseId = UUID.randomUUID();
        when(faseRepository.findById(faseId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> catalogoDeFasesService.alterarDicas(faseId, List.of()))
                .isInstanceOf(RecursoNaoEncontradoException.class);
    }

    @Test
    void alterarDicasDeEtapaDeOutraFaseERecusado() {
        Fase fase = new Fase(1, "Aprendiz de Título", "Descrição.", 30, 50);
        Fase outra = new Fase(2, "Especialista em Introdução", "Descrição.", 180, 120);
        when(faseRepository.findById(fase.getId())).thenReturn(Optional.of(fase));
        when(etapaRepository.findByFaseIdOrderByOrdem(fase.getId())).thenReturn(List.of(etapa(fase, 1, "Título")));
        Etapa intrusa = etapa(outra, 1, "Artigos de Referência");

        assertThatThrownBy(() -> catalogoDeFasesService.alterarDicas(
                fase.getId(), List.of(new DicasDaEtapaRequest(intrusa.getId(), "Dica."))))
                .isInstanceOf(RequisicaoInvalidaException.class);
        assertThat(intrusa.getDicas()).isNull();
    }

    private Etapa etapa(Fase fase, int ordem, String nome) {
        return new Etapa(fase.getId(), ordem, nome, "Enunciado.", null, TipoProducao.TEXTO_CURTO, null, null, 10);
    }
}

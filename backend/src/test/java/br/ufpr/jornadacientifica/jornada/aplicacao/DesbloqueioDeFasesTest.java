package br.ufpr.jornadacientifica.jornada.aplicacao;

import br.ufpr.jornadacientifica.jornada.dominio.Etapa;
import br.ufpr.jornadacientifica.jornada.dominio.Fase;
import br.ufpr.jornadacientifica.jornada.dominio.ProgressoEtapa;
import br.ufpr.jornadacientifica.jornada.dominio.TipoProducao;
import br.ufpr.jornadacientifica.jornada.infra.EtapaRepository;
import br.ufpr.jornadacientifica.jornada.infra.FaseRepository;
import br.ufpr.jornadacientifica.jornada.infra.ProgressoEtapaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * A regra de desbloqueio entre fases (RF12): a fase de ordem N abre quando a N-1 ja
 * esteve concluida.
 */
class DesbloqueioDeFasesTest {

    private final FaseRepository faseRepository = mock(FaseRepository.class);
    private final EtapaRepository etapaRepository = mock(EtapaRepository.class);
    private final ProgressoEtapaRepository progressoEtapaRepository = mock(ProgressoEtapaRepository.class);

    private final DesbloqueioDeFases desbloqueioDeFases =
            new DesbloqueioDeFases(faseRepository, etapaRepository, progressoEtapaRepository);

    private final UUID jornadaId = UUID.randomUUID();

    private Fase fase1;
    private Fase fase2;
    private Etapa titulo;

    @BeforeEach
    void configurarDuasFases() {
        fase1 = new Fase(1, "Aprendiz de Título", "Primeira fase.", 30, 50);
        fase2 = new Fase(2, "Especialista em Introdução", "Segunda fase.", 180, 120);
        titulo = new Etapa(
                fase1.getId(), 1, "Título do Artigo", "Enunciado.", null, TipoProducao.TEXTO_CURTO, 10, 200, 20);

        when(faseRepository.findByOrdem(1)).thenReturn(Optional.of(fase1));
        when(etapaRepository.findByFaseIdOrderByOrdem(fase1.getId())).thenReturn(List.of(titulo));
    }

    @Test
    void aPrimeiraFaseEstaSempreAberta() {
        progressosDaJornada();

        assertThat(desbloqueioDeFases.estaDesbloqueada(jornadaId, fase1)).isTrue();
    }

    @Test
    void aSegundaFaseFicaFechadaEnquantoAPrimeiraNaoEConcluida() {
        progressosDaJornada();

        assertThat(desbloqueioDeFases.estaDesbloqueada(jornadaId, fase2)).isFalse();
    }

    @Test
    void entregarSemAprovacaoNaoAbreAProximaFase() {
        ProgressoEtapa progressoDoTitulo = new ProgressoEtapa(jornadaId, titulo.getId());
        progressoDoTitulo.registrarEnvio();
        progressosDaJornada(progressoDoTitulo);

        assertThat(desbloqueioDeFases.estaDesbloqueada(jornadaId, fase2)).isFalse();
    }

    @Test
    void aSegundaFaseAbreQuandoAPrimeiraEConcluida() {
        progressosDaJornada(aprovado(titulo));

        assertThat(desbloqueioDeFases.estaDesbloqueada(jornadaId, fase2)).isTrue();
    }

    /**
     * Regra 3: o aluno pode reabrir uma etapa aprovada. Se o desbloqueio olhasse
     * "aprovada agora", ele seria expulso da Fase 2 no meio do trabalho.
     */
    @Test
    void reabrirUmaEtapaDaPrimeiraFaseNaoFechaASegunda() {
        ProgressoEtapa progressoDoTitulo = aprovado(titulo);
        progressoDoTitulo.registrarEnvio();
        progressosDaJornada(progressoDoTitulo);

        assertThat(desbloqueioDeFases.estaDesbloqueada(jornadaId, fase2)).isTrue();
    }

    /**
     * Fase cadastrada sem etapa (hoje nenhuma, mas a guarda fica para fase nova). Sem
     * esta guarda, a Fase 4 abriria sozinha atras de uma Fase 3 que ninguem tem como
     * concluir.
     */
    @Test
    void faseAnteriorSemEtapaCadastradaNaoAbreASeguinte() {
        Fase fase3 = new Fase(3, "Arquiteto de Metodologia", "Ainda sem etapas.", 120, 100);
        Fase fase4 = new Fase(4, "Mestre de Resultados", "Ainda sem etapas.", 120, 100);
        when(faseRepository.findByOrdem(3)).thenReturn(Optional.of(fase3));
        when(etapaRepository.findByFaseIdOrderByOrdem(fase3.getId())).thenReturn(List.of());
        progressosDaJornada();

        assertThat(desbloqueioDeFases.estaDesbloqueada(jornadaId, fase4)).isFalse();
    }

    private void progressosDaJornada(ProgressoEtapa... progressos) {
        when(progressoEtapaRepository.findByJornadaId(jornadaId)).thenReturn(List.of(progressos));
    }

    private ProgressoEtapa aprovado(Etapa etapa) {
        ProgressoEtapa progresso = new ProgressoEtapa(jornadaId, etapa.getId());
        progresso.registrarEnvio();
        progresso.aprovar();
        return progresso;
    }
}

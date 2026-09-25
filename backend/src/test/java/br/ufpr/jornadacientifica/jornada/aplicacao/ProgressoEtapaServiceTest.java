package br.ufpr.jornadacientifica.jornada.aplicacao;

import br.ufpr.jornadacientifica.comum.excecao.ConflitoDeEstadoException;
import br.ufpr.jornadacientifica.jornada.api.DecisaoAvaliacao;
import br.ufpr.jornadacientifica.jornada.api.evento.FaseConcluidaEvent;
import br.ufpr.jornadacientifica.jornada.dominio.EstadoProgressoEtapa;
import br.ufpr.jornadacientifica.jornada.dominio.Etapa;
import br.ufpr.jornadacientifica.jornada.dominio.Fase;
import br.ufpr.jornadacientifica.jornada.dominio.ProgressoEtapa;
import br.ufpr.jornadacientifica.jornada.dominio.TipoProducao;
import br.ufpr.jornadacientifica.jornada.infra.EtapaRepository;
import br.ufpr.jornadacientifica.jornada.infra.FaseRepository;
import br.ufpr.jornadacientifica.jornada.infra.JornadaRepository;
import br.ufpr.jornadacientifica.jornada.infra.ProgressoEtapaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.context.ApplicationEventPublisher;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Cobre a publicacao do FaseConcluidaEvent: ele so sai quando a aprovacao deixa TODAS
 * as etapas obrigatorias da fase aprovadas.
 *
 * Repare no que este teste NAO cobre: se o XP dobra ou nao quando a fase fecha duas
 * vezes. Aqui a fase fecha e o evento sai, quantas vezes for — a defesa contra o XP em
 * dobro mora do outro lado, em ConcessaoDeXpServiceTest.
 */
class ProgressoEtapaServiceTest {

    private final ProgressoEtapaRepository progressoEtapaRepository = mock(ProgressoEtapaRepository.class);
    private final JornadaRepository jornadaRepository = mock(JornadaRepository.class);
    private final EtapaRepository etapaRepository = mock(EtapaRepository.class);
    private final FaseRepository faseRepository = mock(FaseRepository.class);
    private final ApplicationEventPublisher eventPublisher = mock(ApplicationEventPublisher.class);

    private final DesbloqueioDeFases desbloqueioDeFases = mock(DesbloqueioDeFases.class);

    private final ProgressoEtapaService progressoEtapaService = new ProgressoEtapaService(
            progressoEtapaRepository,
            jornadaRepository,
            etapaRepository,
            faseRepository,
            desbloqueioDeFases,
            eventPublisher);

    private final UUID jornadaId = UUID.randomUUID();

    /**
     * O progresso do aluno na jornada inteira, que e como o service le o estado das
     * etapas. A lista e devolvida por referencia pelo mock, entao registrar() pode
     * alimenta-la depois do @BeforeEach e o service enxerga.
     */
    private final List<ProgressoEtapa> progressosDaJornada = new ArrayList<>();

    private Fase fase;
    private Etapa primeiraEtapa;
    private Etapa segundaEtapa;

    @BeforeEach
    void configurarFaseComDuasEtapas() {
        progressosDaJornada.clear();
        when(progressoEtapaRepository.findByJornadaId(jornadaId)).thenReturn(progressosDaJornada);

        fase = new Fase(1, "Aprendiz de Título", "Primeira fase.", 30, 50);
        primeiraEtapa = criarEtapa(1, "Título do Artigo", 20);
        segundaEtapa = criarEtapa(2, "Resumo", 20);

        when(faseRepository.findById(fase.getId())).thenReturn(Optional.of(fase));
        when(etapaRepository.findById(primeiraEtapa.getId())).thenReturn(Optional.of(primeiraEtapa));
        when(etapaRepository.findById(segundaEtapa.getId())).thenReturn(Optional.of(segundaEtapa));
        when(etapaRepository.findByFaseIdOrderByOrdem(fase.getId()))
                .thenReturn(List.of(primeiraEtapa, segundaEtapa));

        // O caminho normal destes testes e o de uma fase ja aberta; o teste da fase
        // fechada troca esta resposta.
        when(desbloqueioDeFases.estaDesbloqueada(jornadaId, fase.getId())).thenReturn(true);
    }

    @Test
    void naoDevePublicarFaseConcluidaEnquantoFaltaEtapa() {
        ProgressoEtapa progressoDaPrimeira = progressoEmAnalise(primeiraEtapa);
        ProgressoEtapa progressoDaSegunda = new ProgressoEtapa(jornadaId, segundaEtapa.getId());
        registrar(progressoDaPrimeira, primeiraEtapa);
        registrar(progressoDaSegunda, segundaEtapa);

        progressoEtapaService.registrarAvaliacao(
                jornadaId, primeiraEtapa.getId(), DecisaoAvaliacao.APROVADO, 20);

        verify(eventPublisher, never()).publishEvent(any(FaseConcluidaEvent.class));
    }

    @Test
    void devePublicarFaseConcluidaQuandoAUltimaEtapaObrigatoriaEAprovada() {
        ProgressoEtapa progressoDaPrimeira = progressoEmAnalise(primeiraEtapa);
        progressoDaPrimeira.aprovar();
        ProgressoEtapa progressoDaSegunda = progressoEmAnalise(segundaEtapa);
        registrar(progressoDaPrimeira, primeiraEtapa);
        registrar(progressoDaSegunda, segundaEtapa);

        progressoEtapaService.registrarAvaliacao(
                jornadaId, segundaEtapa.getId(), DecisaoAvaliacao.APROVADO, 20);

        ArgumentCaptor<FaseConcluidaEvent> captor = ArgumentCaptor.forClass(FaseConcluidaEvent.class);
        verify(eventPublisher).publishEvent(captor.capture());
        FaseConcluidaEvent evento = captor.getValue();
        assertThat(evento.jornadaId()).isEqualTo(jornadaId);
        assertThat(evento.faseId()).isEqualTo(fase.getId());
        assertThat(evento.faseOrdem()).isEqualTo(1);
        assertThat(evento.xpConclusaoFase()).isEqualTo(50);
    }

    @Test
    void naoDevePublicarFaseConcluidaQuandoOProfessorPedeRevisao() {
        ProgressoEtapa progressoDaPrimeira = progressoEmAnalise(primeiraEtapa);
        registrar(progressoDaPrimeira, primeiraEtapa);

        progressoEtapaService.registrarAvaliacao(
                jornadaId, primeiraEtapa.getId(), DecisaoAvaliacao.REVISAO_NECESSARIA, 20);

        verify(eventPublisher, never()).publishEvent(any(FaseConcluidaEvent.class));
    }

    /**
     * Fase cadastrada sem etapa (hoje nenhuma, mas a guarda fica para fase nova). Sem
     * esta guarda ela nasceria completa — nenhuma etapa obrigatoria pendente — e daria
     * emblema de graca.
     */
    @Test
    void naoDeveConsiderarConcluidaUmaFaseSemEtapas() {
        Fase faseVazia = new Fase(3, "Arquiteto de Metodologia", "Ainda sem etapas.", 120, 100);
        Etapa etapaDeOutraFase = new Etapa(
                faseVazia.getId(), 1, "Etapa", "Enunciado", null, TipoProducao.TEXTO_CURTO, 1, 10, 10);
        when(faseRepository.findById(faseVazia.getId())).thenReturn(Optional.of(faseVazia));
        when(etapaRepository.findById(etapaDeOutraFase.getId())).thenReturn(Optional.of(etapaDeOutraFase));
        when(etapaRepository.findByFaseIdOrderByOrdem(faseVazia.getId())).thenReturn(List.of());

        ProgressoEtapa progresso = progressoEmAnalise(etapaDeOutraFase);
        registrar(progresso, etapaDeOutraFase);

        progressoEtapaService.registrarAvaliacao(
                jornadaId, etapaDeOutraFase.getId(), DecisaoAvaliacao.APROVADO, 10);

        verify(eventPublisher, never()).publishEvent(any(FaseConcluidaEvent.class));
    }

    /**
     * A reaprovacao volta a fechar a fase e o evento sai de novo — de proposito. Quem
     * publica nao sabe o que gamificacao ja concedeu, entao nao tem como decidir calar.
     */
    @Test
    void devePublicarFaseConcluidaTambemNaReaprovacao() {
        ProgressoEtapa progressoDaPrimeira = progressoEmAnalise(primeiraEtapa);
        progressoDaPrimeira.aprovar();
        ProgressoEtapa progressoDaSegunda = progressoEmAnalise(segundaEtapa);
        progressoDaSegunda.aprovar();
        // O aluno reenviou a segunda etapa depois de aprovada (regra 3).
        progressoDaSegunda.registrarEnvio();
        registrar(progressoDaPrimeira, primeiraEtapa);
        registrar(progressoDaSegunda, segundaEtapa);

        progressoEtapaService.registrarAvaliacao(
                jornadaId, segundaEtapa.getId(), DecisaoAvaliacao.APROVADO, 20);

        verify(eventPublisher).publishEvent(any(FaseConcluidaEvent.class));
    }

    @Test
    void deveAceitarEnvioNaPrimeiraEtapaDaFase() {

        progressoEtapaService.registrarEnvio(jornadaId, primeiraEtapa.getId());

        ArgumentCaptor<ProgressoEtapa> captor = ArgumentCaptor.forClass(ProgressoEtapa.class);
        verify(progressoEtapaRepository).save(captor.capture());
        assertThat(captor.getValue().getEstado()).isEqualTo(EstadoProgressoEtapa.EM_ANALISE);
    }

    /**
     * RF25: a etapa seguinte nao pode ser iniciada antes da anterior. A recusa vem com
     * codigo, que e o contrato que a tela usa para distinguir este 409 dos outros.
     */
    @Test
    void deveRecusarEnvioNaSegundaEtapaAntesDaPrimeira() {

        assertThatThrownBy(() -> progressoEtapaService.registrarEnvio(jornadaId, segundaEtapa.getId()))
                .isInstanceOf(ConflitoDeEstadoException.class)
                .hasFieldOrPropertyWithValue("codigo", "ETAPA_BLOQUEADA");

        verify(progressoEtapaRepository, never()).save(any(ProgressoEtapa.class));
    }

    /**
     * RF12: nao adianta a etapa estar em ordem se a fase inteira ainda esta fechada. A
     * checagem da fase vem antes da checagem da etapa.
     */
    @Test
    void deveRecusarEnvioEmEtapaDeFaseBloqueada() {
        when(desbloqueioDeFases.estaDesbloqueada(jornadaId, fase.getId())).thenReturn(false);

        assertThatThrownBy(() -> progressoEtapaService.registrarEnvio(jornadaId, primeiraEtapa.getId()))
                .isInstanceOf(ConflitoDeEstadoException.class)
                .hasFieldOrPropertyWithValue("codigo", "FASE_BLOQUEADA");

        verify(progressoEtapaRepository, never()).save(any(ProgressoEtapa.class));
    }

    /**
     * JC0089: enviar a primeira nao basta. Com ela esperando o professor, o envio da
     * segunda e recusado com 409, e a mensagem diz o que o aluno precisa esperar.
     */
    @Test
    void deveRecusarEnvioNaSegundaEtapaComAPrimeiraAindaEmAnalise() {
        ProgressoEtapa progressoDaPrimeira = progressoEmAnalise(primeiraEtapa);
        registrar(progressoDaPrimeira, primeiraEtapa);

        assertThatThrownBy(() -> progressoEtapaService.registrarEnvio(jornadaId, segundaEtapa.getId()))
                .isInstanceOf(ConflitoDeEstadoException.class)
                .hasFieldOrPropertyWithValue("codigo", "ETAPA_BLOQUEADA")
                .hasMessageContaining("aguarde a aprovacao da etapa anterior");

        verify(progressoEtapaRepository, never()).save(any(ProgressoEtapa.class));
    }

    @Test
    void deveAceitarEnvioNaSegundaEtapaDepoisQueAPrimeiraFoiAprovada() {
        ProgressoEtapa progressoDaPrimeira = progressoEmAnalise(primeiraEtapa);
        progressoDaPrimeira.aprovar();
        registrar(progressoDaPrimeira, primeiraEtapa);

        progressoEtapaService.registrarEnvio(jornadaId, segundaEtapa.getId());

        verify(progressoEtapaRepository).save(any(ProgressoEtapa.class));
    }

    private Etapa criarEtapa(int ordem, String nome, int xpConclusao) {
        return new Etapa(
                fase.getId(),
                ordem,
                nome,
                "Enunciado da etapa.",
                null,
                TipoProducao.TEXTO_CURTO,
                10,
                200,
                xpConclusao);
    }

    private ProgressoEtapa progressoEmAnalise(Etapa etapa) {
        ProgressoEtapa progresso = new ProgressoEtapa(jornadaId, etapa.getId());
        progresso.registrarEnvio();
        return progresso;
    }

    /**
     * Coloca um progresso no lugar onde o service o procura: tanto na busca pontual por
     * (jornada, etapa) quanto na lista da jornada inteira, que e a que alimenta a
     * SequenciaDeEtapas. Etapa que nao passa por aqui conta como NAO_INICIADA.
     */
    private void registrar(ProgressoEtapa progresso, Etapa etapa) {
        when(progressoEtapaRepository.findByJornadaIdAndEtapaId(jornadaId, etapa.getId()))
                .thenReturn(Optional.of(progresso));
        progressosDaJornada.add(progresso);
    }
}

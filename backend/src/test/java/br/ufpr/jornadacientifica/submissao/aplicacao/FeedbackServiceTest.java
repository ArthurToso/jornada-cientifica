package br.ufpr.jornadacientifica.submissao.aplicacao;

import br.ufpr.jornadacientifica.comum.excecao.ConflitoDeEstadoException;
import br.ufpr.jornadacientifica.comum.excecao.RecursoNaoEncontradoException;
import br.ufpr.jornadacientifica.jornada.JornadaFacade;
import br.ufpr.jornadacientifica.jornada.api.DecisaoAvaliacao;
import br.ufpr.jornadacientifica.jornada.api.EtapaDTO;
import br.ufpr.jornadacientifica.jornada.api.ResultadoAvaliacaoDTO;
import br.ufpr.jornadacientifica.submissao.api.FeedbackDTO;
import br.ufpr.jornadacientifica.submissao.api.evento.SubmissaoAprovadaEvent;
import br.ufpr.jornadacientifica.submissao.dominio.Decisao;
import br.ufpr.jornadacientifica.submissao.dominio.FormatoConteudo;
import br.ufpr.jornadacientifica.submissao.dominio.Submissao;
import br.ufpr.jornadacientifica.submissao.infra.FeedbackRepository;
import br.ufpr.jornadacientifica.submissao.infra.SubmissaoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.access.AccessDeniedException;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class FeedbackServiceTest {

    private final FeedbackRepository feedbackRepository = mock(FeedbackRepository.class);
    private final SubmissaoRepository submissaoRepository = mock(SubmissaoRepository.class);
    private final JornadaFacade jornadaFacade = mock(JornadaFacade.class);
    private final VerificacaoVinculoProfessorAluno verificacaoVinculo =
            mock(VerificacaoVinculoProfessorAluno.class);
    private final ApplicationEventPublisher eventPublisher = mock(ApplicationEventPublisher.class);

    private final FeedbackService feedbackService = new FeedbackService(
            feedbackRepository, submissaoRepository, jornadaFacade, verificacaoVinculo, eventPublisher);

    private final UUID jornadaId = UUID.randomUUID();
    private final UUID etapaId = UUID.randomUUID();
    private final UUID alunoId = UUID.randomUUID();
    private final UUID professorId = UUID.randomUUID();

    private Submissao submissao;

    @BeforeEach
    void configurarCenarioFeliz() {
        submissao = Submissao.deTexto(jornadaId, etapaId, 1, FormatoConteudo.TEXTO_CURTO, "Meu Titulo do Artigo", alunoId);

        when(submissaoRepository.findById(submissao.getId())).thenReturn(Optional.of(submissao));
        when(submissaoRepository.findTopByJornadaIdAndEtapaIdOrderByNumeroVersaoDesc(jornadaId, etapaId))
                .thenReturn(Optional.of(submissao));
        when(feedbackRepository.existsBySubmissaoId(submissao.getId())).thenReturn(false);
        when(verificacaoVinculo.professorPodeAvaliarAluno(professorId, alunoId)).thenReturn(true);
        when(jornadaFacade.obterEtapa(etapaId)).thenReturn(Optional.of(
                new EtapaDTO(etapaId, UUID.randomUUID(), "Titulo do Artigo", "TEXTO_CURTO", 10, 200, 20)));
        when(jornadaFacade.registrarAvaliacao(any(), any(), any(), anyInt()))
                .thenReturn(new ResultadoAvaliacaoDTO("APROVADA", true));
    }

    @Test
    void deveRegistrarFeedbackEMoverEstadoDaEtapaNaMesmaChamada() {
        FeedbackDTO resultado =
                feedbackService.avaliar(submissao.getId(), professorId, Decisao.APROVADO, "Bom titulo.");

        assertThat(resultado.decisao()).isEqualTo("APROVADO");
        assertThat(resultado.submissaoId()).isEqualTo(submissao.getId());
        verify(jornadaFacade).registrarAvaliacao(jornadaId, etapaId, DecisaoAvaliacao.APROVADO, 20);
    }

    @Test
    void devePublicarEventoNaPrimeiraAprovacao() {
        feedbackService.avaliar(submissao.getId(), professorId, Decisao.APROVADO, "Bom titulo.");

        ArgumentCaptor<SubmissaoAprovadaEvent> captor = ArgumentCaptor.forClass(SubmissaoAprovadaEvent.class);
        verify(eventPublisher).publishEvent(captor.capture());
        SubmissaoAprovadaEvent evento = captor.getValue();
        assertThat(evento.jornadaId()).isEqualTo(jornadaId);
        assertThat(evento.etapaId()).isEqualTo(etapaId);
        assertThat(evento.xpConclusaoEtapa()).isEqualTo(20);
    }

    /** Regra 3: reaprovacao nao concede XP de novo, entao tambem nao publica o evento. */
    @Test
    void naoDevePublicarEventoQuandoNaoForAPrimeiraAprovacao() {
        when(jornadaFacade.registrarAvaliacao(any(), any(), any(), anyInt()))
                .thenReturn(new ResultadoAvaliacaoDTO("APROVADA", false));

        feedbackService.avaliar(submissao.getId(), professorId, Decisao.APROVADO, "Continua bom.");

        verify(eventPublisher, never()).publishEvent(any(SubmissaoAprovadaEvent.class));
    }

    @Test
    void naoDevePublicarEventoQuandoADecisaoForRevisaoNecessaria() {
        when(jornadaFacade.registrarAvaliacao(any(), any(), any(), anyInt()))
                .thenReturn(new ResultadoAvaliacaoDTO("REVISAO_NECESSARIA", false));

        feedbackService.avaliar(submissao.getId(), professorId, Decisao.REVISAO_NECESSARIA, "Especifique mais.");

        verify(eventPublisher, never()).publishEvent(any(SubmissaoAprovadaEvent.class));
        verify(jornadaFacade).registrarAvaliacao(jornadaId, etapaId, DecisaoAvaliacao.REVISAO_NECESSARIA, 20);
    }

    @Test
    void deveRejeitarAvaliarUmaSubmissaoQueJaFoiAvaliada() {
        when(feedbackRepository.existsBySubmissaoId(submissao.getId())).thenReturn(true);

        assertThatThrownBy(() ->
                feedbackService.avaliar(submissao.getId(), professorId, Decisao.APROVADO, "Bom."))
                .isInstanceOf(ConflitoDeEstadoException.class);
    }

    @Test
    void deveRejeitarAvaliarUmaVersaoQueDeixouDeSerAMaisRecente() {
        Submissao versaoMaisNova = Submissao.deTexto(jornadaId, etapaId, 2, FormatoConteudo.TEXTO_CURTO, "Titulo revisado pelo aluno", alunoId);
        when(submissaoRepository.findTopByJornadaIdAndEtapaIdOrderByNumeroVersaoDesc(jornadaId, etapaId))
                .thenReturn(Optional.of(versaoMaisNova));

        assertThatThrownBy(() ->
                feedbackService.avaliar(submissao.getId(), professorId, Decisao.APROVADO, "Bom."))
                .isInstanceOf(ConflitoDeEstadoException.class);

        verify(jornadaFacade, never()).registrarAvaliacao(any(), any(), any(), anyInt());
    }

    @Test
    void deveRejeitarQuandoProfessorNaoPodeAvaliarOAluno() {
        when(verificacaoVinculo.professorPodeAvaliarAluno(professorId, alunoId)).thenReturn(false);

        assertThatThrownBy(() ->
                feedbackService.avaliar(submissao.getId(), professorId, Decisao.APROVADO, "Bom."))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void deveLancarRecursoNaoEncontradoQuandoSubmissaoNaoExiste() {
        UUID inexistente = UUID.randomUUID();
        when(submissaoRepository.findById(inexistente)).thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                feedbackService.avaliar(inexistente, professorId, Decisao.APROVADO, "Bom."))
                .isInstanceOf(RecursoNaoEncontradoException.class);
    }
}

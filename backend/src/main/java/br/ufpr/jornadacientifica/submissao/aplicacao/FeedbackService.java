package br.ufpr.jornadacientifica.submissao.aplicacao;

import br.ufpr.jornadacientifica.comum.excecao.ConflitoDeEstadoException;
import br.ufpr.jornadacientifica.comum.excecao.RecursoNaoEncontradoException;
import br.ufpr.jornadacientifica.jornada.JornadaFacade;
import br.ufpr.jornadacientifica.jornada.api.DecisaoAvaliacao;
import br.ufpr.jornadacientifica.jornada.api.EtapaDTO;
import br.ufpr.jornadacientifica.jornada.api.ResultadoAvaliacaoDTO;
import br.ufpr.jornadacientifica.submissao.api.FeedbackDTO;
import br.ufpr.jornadacientifica.submissao.api.evento.SubmissaoAprovadaEvent;
import br.ufpr.jornadacientifica.submissao.api.evento.SubmissaoAvaliadaEvent;
import br.ufpr.jornadacientifica.submissao.dominio.Decisao;
import br.ufpr.jornadacientifica.submissao.dominio.Feedback;
import br.ufpr.jornadacientifica.submissao.dominio.Submissao;
import br.ufpr.jornadacientifica.submissao.infra.FeedbackRepository;
import br.ufpr.jornadacientifica.submissao.infra.SubmissaoRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
public class FeedbackService {

    private final FeedbackRepository feedbackRepository;
    private final SubmissaoRepository submissaoRepository;
    private final JornadaFacade jornadaFacade;
    private final VerificacaoVinculoProfessorAluno verificacaoVinculo;
    private final ApplicationEventPublisher eventPublisher;

    public FeedbackService(
            FeedbackRepository feedbackRepository,
            SubmissaoRepository submissaoRepository,
            JornadaFacade jornadaFacade,
            VerificacaoVinculoProfessorAluno verificacaoVinculo,
            ApplicationEventPublisher eventPublisher) {
        this.feedbackRepository = feedbackRepository;
        this.submissaoRepository = submissaoRepository;
        this.jornadaFacade = jornadaFacade;
        this.verificacaoVinculo = verificacaoVinculo;
        this.eventPublisher = eventPublisher;
    }

    /**
     * Registra a avaliacao do professor sobre uma submissao especifica e move o estado
     * da etapa, tudo dentro da MESMA transacao (JornadaFacade roda com propagacao
     * REQUIRED) — o Feedback e o novo estado da etapa commitam juntos, ou nenhum dos
     * dois commita.
     *
     * Publica dois eventos independentes: SubmissaoAvaliadaEvent sempre (o aviso ao
     * aluno, RF29) e SubmissaoAprovadaEvent so na primeira aprovacao (o XP). Os dois so
     * chegam aos ouvintes depois do commit (@TransactionalEventListener): se esta
     * transacao falhar, ninguem e avisado e nenhum XP e concedido.
     */
    @Transactional
    public FeedbackDTO avaliar(UUID submissaoId, UUID professorId, Decisao decisao, String comentario) {
        exigirComentarioQuandoPedeRevisao(decisao, comentario);

        Submissao submissao = submissaoRepository.findById(submissaoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Submissao nao encontrada."));

        if (!verificacaoVinculo.professorPodeAvaliarAluno(professorId, submissao.getEnviadaPor())) {
            throw new AccessDeniedException("Professor nao pode avaliar este aluno.");
        }
        if (feedbackRepository.existsBySubmissaoId(submissaoId)) {
            throw new ConflitoDeEstadoException("Esta submissao ja foi avaliada.");
        }
        exigirQueSejaAVersaoMaisRecente(submissao);

        EtapaDTO etapa = jornadaFacade.obterEtapa(submissao.getEtapaId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Etapa nao encontrada."));

        Feedback feedback = new Feedback(submissaoId, professorId, decisao, comentario);
        feedbackRepository.save(feedback);

        ResultadoAvaliacaoDTO resultado = jornadaFacade.registrarAvaliacao(
                submissao.getJornadaId(), submissao.getEtapaId(), converter(decisao), etapa.xpConclusao());

        publicarAvaliacao(submissao, etapa, feedback);
        if (decisao == Decisao.APROVADO && resultado.primeiraAprovacao()) {
            publicarAprovacao(submissao, etapa, feedback);
        }

        return FeedbackDTO.de(feedback);
    }

    @Transactional(readOnly = true)
    public Optional<FeedbackDTO> buscarPorSubmissao(UUID submissaoId) {
        return feedbackRepository.findBySubmissaoId(submissaoId).map(FeedbackDTO::de);
    }

    /**
     * Pedir revisao sem dizer o que corrigir deixa o aluno sem acao possivel, entao o
     * comentario e obrigatorio nesse caso. Numa aprovacao ele e opcional.
     *
     * A checagem mora aqui, e nao numa anotacao no DTO de entrada, por dois motivos: a
     * regra e condicional (depende da decisao) e este e o unico caminho que cria
     * Feedback — validar aqui vale para qualquer chamador, hoje e depois.
     */
    private void exigirComentarioQuandoPedeRevisao(Decisao decisao, String comentario) {
        if (decisao != Decisao.REVISAO_NECESSARIA) {
            return;
        }
        if (comentario == null || comentario.isBlank()) {
            throw new ComentarioObrigatorioException(
                    "Comentario e obrigatorio quando a decisao e REVISAO_NECESSARIA.");
        }
    }

    /**
     * O professor pode ter aberto a tela de avaliacao e, nesse meio tempo, o aluno ter
     * reenviado. Avaliar uma versao que ja foi superada deixaria o estado da etapa
     * dessincronizado do que o aluno esta vendo, entao rejeitamos.
     */
    private void exigirQueSejaAVersaoMaisRecente(Submissao submissao) {
        Submissao maisRecente = submissaoRepository
                .findTopByJornadaIdAndEtapaIdOrderByNumeroVersaoDesc(
                        submissao.getJornadaId(), submissao.getEtapaId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Submissao nao encontrada."));

        if (!maisRecente.getId().equals(submissao.getId())) {
            throw new ConflitoDeEstadoException(
                    "O aluno enviou uma versao mais recente. Avalie a versao "
                            + maisRecente.getNumeroVersao() + ".");
        }
    }

    /** O aluno e quem enviou a submissao: enviadaPor guarda o id do usuario. */
    private void publicarAvaliacao(Submissao submissao, EtapaDTO etapa, Feedback feedback) {
        SubmissaoAvaliadaEvent evento = new SubmissaoAvaliadaEvent(
                submissao.getId(),
                submissao.getEnviadaPor(),
                submissao.getEtapaId(),
                etapa.nome(),
                etapa.faseId(),
                feedback.getDecisao().name(),
                feedback.getAvaliadoEm());
        eventPublisher.publishEvent(evento);
    }

    private void publicarAprovacao(Submissao submissao, EtapaDTO etapa, Feedback feedback) {
        SubmissaoAprovadaEvent evento = new SubmissaoAprovadaEvent(
                submissao.getId(),
                submissao.getJornadaId(),
                submissao.getEtapaId(),
                etapa.xpConclusao(),
                feedback.getAvaliadoEm());
        eventPublisher.publishEvent(evento);
    }

    /**
     * Traduz o enum interno de submissao para o enum publico que jornada expoe na sua
     * Facade. Sao dois tipos distintos de proposito: submissao nao pode importar
     * jornada.dominio, e jornada nao deve depender do enum interno de submissao.
     */
    private DecisaoAvaliacao converter(Decisao decisao) {
        if (decisao == Decisao.APROVADO) {
            return DecisaoAvaliacao.APROVADO;
        }
        return DecisaoAvaliacao.REVISAO_NECESSARIA;
    }
}

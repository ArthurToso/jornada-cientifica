package br.ufpr.jornadacientifica.submissao.aplicacao;

import br.ufpr.jornadacientifica.comum.excecao.RecursoNaoEncontradoException;
import br.ufpr.jornadacientifica.identidade.IdentidadeFacade;
import br.ufpr.jornadacientifica.identidade.api.UsuarioDTO;
import br.ufpr.jornadacientifica.jornada.JornadaFacade;
import br.ufpr.jornadacientifica.jornada.api.EtapaDTO;
import br.ufpr.jornadacientifica.jornada.api.EtapaEmAnaliseDTO;
import br.ufpr.jornadacientifica.submissao.api.AvaliacaoRealizadaDTO;
import br.ufpr.jornadacientifica.submissao.api.DetalheAvaliacaoDTO;
import br.ufpr.jornadacientifica.submissao.api.PendenteDeAvaliacaoDTO;
import br.ufpr.jornadacientifica.submissao.api.SubmissaoNoHistoricoDTO;
import br.ufpr.jornadacientifica.submissao.dominio.Feedback;
import br.ufpr.jornadacientifica.submissao.dominio.Submissao;
import br.ufpr.jornadacientifica.submissao.infra.FeedbackRepository;
import br.ufpr.jornadacientifica.submissao.infra.SubmissaoRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Visoes de leitura da fila de avaliacao do professor.
 *
 * Estas consultas cruzam tres modulos: o estado EM_ANALISE mora em {@code jornada}, a
 * submissao em {@code submissao} e o nome do aluno em {@code identidade} — cada um
 * acessado pela sua Facade, nunca por repository de outro modulo.
 */
@Service
public class AvaliacaoService {

    private static final String ALUNO_DESCONHECIDO = "(aluno nao encontrado)";

    private final SubmissaoRepository submissaoRepository;
    private final FeedbackRepository feedbackRepository;
    private final HistoricoSubmissaoService historicoSubmissaoService;
    private final JornadaFacade jornadaFacade;
    private final IdentidadeFacade identidadeFacade;
    private final VerificacaoVinculoProfessorAluno verificacaoVinculo;

    public AvaliacaoService(
            SubmissaoRepository submissaoRepository,
            FeedbackRepository feedbackRepository,
            HistoricoSubmissaoService historicoSubmissaoService,
            JornadaFacade jornadaFacade,
            IdentidadeFacade identidadeFacade,
            VerificacaoVinculoProfessorAluno verificacaoVinculo) {
        this.submissaoRepository = submissaoRepository;
        this.feedbackRepository = feedbackRepository;
        this.historicoSubmissaoService = historicoSubmissaoService;
        this.jornadaFacade = jornadaFacade;
        this.identidadeFacade = identidadeFacade;
        this.verificacaoVinculo = verificacaoVinculo;
    }

    /**
     * Fila de submissoes aguardando parecer DESTE professor, as que esperam ha mais
     * tempo primeiro (a ordem ja vem de listarEtapasEmAnalise).
     *
     * O filtro por turma acontece aqui, e nao em {@code jornada}: o estado EM_ANALISE
     * e de la, mas quem sabe de vinculo e {@code turma}, e jornada nao conhece turma
     * para este fim. Sem este filtro a fila mostraria alunos de outros professores e o
     * clique morreria em 403 no FeedbackService — a checagem existiria, mas depois de
     * ja ter vazado o nome do aluno e o titulo da etapa (regra 6).
     *
     * Faz uma consulta por etapa da fila para achar a submissao e o nome do aluno.
     * Aceitavel no tamanho de turma deste trabalho; se a fila crescer, o caminho e uma
     * consulta em lote, nao um cache.
     */
    @Transactional(readOnly = true)
    public List<PendenteDeAvaliacaoDTO> listarPendentes(UUID professorId) {
        List<UUID> alunosDoProfessor = verificacaoVinculo.alunosQueEsteProfessorAvalia(professorId);
        if (alunosDoProfessor.isEmpty()) {
            return List.of();
        }

        List<EtapaEmAnaliseDTO> etapasEmAnalise = jornadaFacade.listarEtapasEmAnalise();

        List<PendenteDeAvaliacaoDTO> pendentes = new ArrayList<>();
        Instant agora = Instant.now();
        for (EtapaEmAnaliseDTO emAnalise : etapasEmAnalise) {
            if (!alunosDoProfessor.contains(emAnalise.alunoId())) {
                continue;
            }
            Optional<Submissao> submissao = submissaoRepository
                    .findTopByJornadaIdAndEtapaIdOrderByNumeroVersaoDesc(
                            emAnalise.jornadaId(), emAnalise.etapaId());
            if (submissao.isEmpty()) {
                continue;
            }
            pendentes.add(montarPendente(emAnalise, submissao.get(), agora));
        }
        return pendentes;
    }

    /**
     * Pareceres que este professor ja registrou, do mais recente para o mais antigo.
     *
     * Filtra pelo professorId do Feedback, e nao pela turma: e o registro do que ESTE
     * professor decidiu. Como Feedback e imutavel e nunca deletado (regra 2), a lista
     * e o historico completo das avaliacoes dele — nao ha paginacao ainda; se a lista
     * crescer demais, o caminho e paginar aqui, nao filtrar por data na tela.
     *
     * As submissoes vem numa consulta so (findAllById) para nao repetir ida ao banco
     * por parecer. Os nomes de aluno e etapa, que moram em outros modulos, sao
     * resolvidos pela Facade e memorizados num mapa local: varios pareceres costumam
     * ser do mesmo aluno e da mesma etapa.
     */
    @Transactional(readOnly = true)
    public List<AvaliacaoRealizadaDTO> listarAvaliadasPor(UUID professorId) {
        List<Feedback> feedbacks = feedbackRepository.findByProfessorIdOrderByAvaliadoEmDesc(professorId);
        if (feedbacks.isEmpty()) {
            return List.of();
        }

        Map<UUID, Submissao> submissaoPorId = carregarSubmissoes(feedbacks);
        Map<UUID, String> nomeDeAlunoJaResolvido = new HashMap<>();
        Map<UUID, String> nomeDeEtapaJaResolvido = new HashMap<>();

        List<AvaliacaoRealizadaDTO> avaliadas = new ArrayList<>();
        for (Feedback feedback : feedbacks) {
            Submissao submissao = submissaoPorId.get(feedback.getSubmissaoId());
            if (submissao == null) {
                continue;
            }
            avaliadas.add(new AvaliacaoRealizadaDTO(
                    submissao.getId(),
                    submissao.getEtapaId(),
                    nomeDeEtapaJaResolvido.computeIfAbsent(submissao.getEtapaId(), this::nomeDaEtapa),
                    nomeDeAlunoJaResolvido.computeIfAbsent(submissao.getEnviadaPor(), this::nomeDoAluno),
                    submissao.getNumeroVersao(),
                    submissao.getEnviadaEm(),
                    feedback.getDecisao().name(),
                    feedback.getComentario(),
                    feedback.getAvaliadoEm()));
        }
        return avaliadas;
    }

    /**
     * Submissao especifica + historico do aluno naquela etapa.
     *
     * Filtrar a fila nao basta: esta rota recebe o id na URL, entao um professor
     * chegaria ao trabalho de um aluno de outra turma digitando o UUID. E o mesmo
     * furo que a V10 fechou no download de arquivo, na rota de leitura do texto.
     */
    @Transactional(readOnly = true)
    public DetalheAvaliacaoDTO obterDetalhe(UUID submissaoId, UUID professorId) {
        Submissao submissao = submissaoRepository.findById(submissaoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Submissao nao encontrada."));

        if (!verificacaoVinculo.professorPodeAvaliarAluno(professorId, submissao.getEnviadaPor())) {
            throw new AccessDeniedException("Este aluno nao e de nenhuma turma sua.");
        }

        List<SubmissaoNoHistoricoDTO> historico =
                historicoSubmissaoService.listar(submissao.getJornadaId(), submissao.getEtapaId());

        SubmissaoNoHistoricoDTO estaSubmissao = null;
        for (SubmissaoNoHistoricoDTO item : historico) {
            if (item.id().equals(submissaoId)) {
                estaSubmissao = item;
            }
        }

        return new DetalheAvaliacaoDTO(
                submissaoId,
                submissao.getEtapaId(),
                nomeDaEtapa(submissao.getEtapaId()),
                nomeDoAluno(submissao.getEnviadaPor()),
                submissao.getEnviadaPor(),
                ehAVersaoMaisRecente(submissao),
                estaSubmissao,
                historico);
    }

    private Map<UUID, Submissao> carregarSubmissoes(List<Feedback> feedbacks) {
        List<UUID> ids = new ArrayList<>();
        for (Feedback feedback : feedbacks) {
            ids.add(feedback.getSubmissaoId());
        }

        Map<UUID, Submissao> submissaoPorId = new HashMap<>();
        for (Submissao submissao : submissaoRepository.findAllById(ids)) {
            submissaoPorId.put(submissao.getId(), submissao);
        }
        return submissaoPorId;
    }

    private PendenteDeAvaliacaoDTO montarPendente(
            EtapaEmAnaliseDTO emAnalise, Submissao submissao, Instant agora) {
        long minutosDeEspera = Duration.between(submissao.getEnviadaEm(), agora).toMinutes();
        return new PendenteDeAvaliacaoDTO(
                submissao.getId(),
                emAnalise.etapaId(),
                emAnalise.etapaNome(),
                emAnalise.faseNome(),
                nomeDoAluno(emAnalise.alunoId()),
                submissao.getNumeroVersao(),
                submissao.getEnviadaEm(),
                minutosDeEspera);
    }

    private boolean ehAVersaoMaisRecente(Submissao submissao) {
        Optional<Submissao> maisRecente = submissaoRepository
                .findTopByJornadaIdAndEtapaIdOrderByNumeroVersaoDesc(
                        submissao.getJornadaId(), submissao.getEtapaId());
        return maisRecente.isPresent() && maisRecente.get().getId().equals(submissao.getId());
    }

    private String nomeDoAluno(UUID alunoId) {
        Optional<UsuarioDTO> aluno = identidadeFacade.obterUsuario(alunoId);
        if (aluno.isEmpty()) {
            return ALUNO_DESCONHECIDO;
        }
        return aluno.get().nomeCompleto();
    }

    private String nomeDaEtapa(UUID etapaId) {
        Optional<EtapaDTO> etapa = jornadaFacade.obterEtapa(etapaId);
        if (etapa.isEmpty()) {
            return "";
        }
        return etapa.get().nome();
    }
}

package br.ufpr.jornadacientifica.submissao.aplicacao;

import br.ufpr.jornadacientifica.comum.excecao.RecursoNaoEncontradoException;
import br.ufpr.jornadacientifica.identidade.IdentidadeFacade;
import br.ufpr.jornadacientifica.identidade.api.UsuarioDTO;
import br.ufpr.jornadacientifica.jornada.JornadaFacade;
import br.ufpr.jornadacientifica.jornada.api.EtapaDTO;
import br.ufpr.jornadacientifica.jornada.api.EtapaEmAnaliseDTO;
import br.ufpr.jornadacientifica.submissao.api.DetalheAvaliacaoDTO;
import br.ufpr.jornadacientifica.submissao.api.PendenteDeAvaliacaoDTO;
import br.ufpr.jornadacientifica.submissao.api.SubmissaoNoHistoricoDTO;
import br.ufpr.jornadacientifica.submissao.dominio.Submissao;
import br.ufpr.jornadacientifica.submissao.infra.SubmissaoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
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
    private final HistoricoSubmissaoService historicoSubmissaoService;
    private final JornadaFacade jornadaFacade;
    private final IdentidadeFacade identidadeFacade;

    public AvaliacaoService(
            SubmissaoRepository submissaoRepository,
            HistoricoSubmissaoService historicoSubmissaoService,
            JornadaFacade jornadaFacade,
            IdentidadeFacade identidadeFacade) {
        this.submissaoRepository = submissaoRepository;
        this.historicoSubmissaoService = historicoSubmissaoService;
        this.jornadaFacade = jornadaFacade;
        this.identidadeFacade = identidadeFacade;
    }

    /**
     * Fila de submissoes aguardando parecer, as que esperam ha mais tempo primeiro
     * (a ordem ja vem de listarEtapasEmAnalise).
     *
     * Faz uma consulta por etapa da fila para achar a submissao e o nome do aluno.
     * Aceitavel no tamanho de turma deste trabalho; se a fila crescer, o caminho e uma
     * consulta em lote, nao um cache.
     */
    @Transactional(readOnly = true)
    public List<PendenteDeAvaliacaoDTO> listarPendentes() {
        List<EtapaEmAnaliseDTO> etapasEmAnalise = jornadaFacade.listarEtapasEmAnalise();

        List<PendenteDeAvaliacaoDTO> pendentes = new ArrayList<>();
        Instant agora = Instant.now();
        for (EtapaEmAnaliseDTO emAnalise : etapasEmAnalise) {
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

    /** Submissao especifica + historico do aluno naquela etapa. */
    @Transactional(readOnly = true)
    public DetalheAvaliacaoDTO obterDetalhe(UUID submissaoId) {
        Submissao submissao = submissaoRepository.findById(submissaoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Submissao nao encontrada."));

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
                ehAVersaoMaisRecente(submissao),
                estaSubmissao,
                historico);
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

package br.ufpr.jornadacientifica.jornada.aplicacao;

import br.ufpr.jornadacientifica.comum.excecao.ConflitoDeEstadoException;
import br.ufpr.jornadacientifica.comum.excecao.RecursoNaoEncontradoException;
import br.ufpr.jornadacientifica.jornada.api.DecisaoAvaliacao;
import br.ufpr.jornadacientifica.jornada.api.EtapaEmAnaliseDTO;
import br.ufpr.jornadacientifica.jornada.api.ProgressoEtapaDTO;
import br.ufpr.jornadacientifica.jornada.api.ResultadoAvaliacaoDTO;
import br.ufpr.jornadacientifica.jornada.api.evento.FaseConcluidaEvent;
import br.ufpr.jornadacientifica.jornada.dominio.EstadoProgressoEtapa;
import br.ufpr.jornadacientifica.jornada.dominio.Etapa;
import br.ufpr.jornadacientifica.jornada.dominio.Fase;
import br.ufpr.jornadacientifica.jornada.dominio.Jornada;
import br.ufpr.jornadacientifica.jornada.dominio.ProgressoEtapa;
import br.ufpr.jornadacientifica.jornada.dominio.SequenciaDeEtapas;
import br.ufpr.jornadacientifica.jornada.infra.EtapaRepository;
import br.ufpr.jornadacientifica.jornada.infra.FaseRepository;
import br.ufpr.jornadacientifica.jornada.infra.JornadaRepository;
import br.ufpr.jornadacientifica.jornada.infra.ProgressoEtapaRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class ProgressoEtapaService {

    private final ProgressoEtapaRepository progressoEtapaRepository;
    private final JornadaRepository jornadaRepository;
    private final EtapaRepository etapaRepository;
    private final FaseRepository faseRepository;
    private final DesbloqueioDeFases desbloqueioDeFases;
    private final ApplicationEventPublisher eventPublisher;

    public ProgressoEtapaService(
            ProgressoEtapaRepository progressoEtapaRepository,
            JornadaRepository jornadaRepository,
            EtapaRepository etapaRepository,
            FaseRepository faseRepository,
            DesbloqueioDeFases desbloqueioDeFases,
            ApplicationEventPublisher eventPublisher) {
        this.progressoEtapaRepository = progressoEtapaRepository;
        this.jornadaRepository = jornadaRepository;
        this.etapaRepository = etapaRepository;
        this.faseRepository = faseRepository;
        this.desbloqueioDeFases = desbloqueioDeFases;
        this.eventPublisher = eventPublisher;
    }

    /**
     * Etapas aguardando parecer do professor, as que esperam ha mais tempo primeiro.
     * Usado pela fila de avaliacao em {@code submissao}, que cruza este resultado com
     * a submissao correspondente de cada etapa.
     */
    @Transactional(readOnly = true)
    public List<EtapaEmAnaliseDTO> listarEtapasEmAnalise() {
        List<ProgressoEtapa> progressos =
                progressoEtapaRepository.findByEstadoOrderByAtualizadaEm(EstadoProgressoEtapa.EM_ANALISE);

        List<EtapaEmAnaliseDTO> emAnalise = new ArrayList<>();
        for (ProgressoEtapa progresso : progressos) {
            Optional<Jornada> jornada = jornadaRepository.findById(progresso.getJornadaId());
            Optional<Etapa> etapa = etapaRepository.findById(progresso.getEtapaId());
            if (jornada.isEmpty() || etapa.isEmpty()) {
                continue;
            }
            emAnalise.add(new EtapaEmAnaliseDTO(
                    progresso.getJornadaId(),
                    jornada.get().getAlunoId(),
                    progresso.getEtapaId(),
                    etapa.get().getNome(),
                    nomeDaFase(etapa.get().getFaseId()),
                    progresso.getAtualizadaEm()));
        }
        return emAnalise;
    }

    private String nomeDaFase(UUID faseId) {
        Optional<Fase> fase = faseRepository.findById(faseId);
        if (fase.isEmpty()) {
            return "";
        }
        return fase.get().getNome();
    }

    /**
     * Registra o envio de uma submissao. Chamado pela JornadaFacade a partir do
     * SubmissaoService (fatia seguinte) — roda com propagacao REQUIRED (padrao do
     * Spring quando nao se especifica outra), entao participa da MESMA transacao de
     * quem chamou. Isso e proposital: se a submissao nao for salva, a mudanca de
     * estado tambem nao pode ser — os dois ou commitam juntos, ou nenhum commita.
     */
    @Transactional
    public ProgressoEtapaDTO registrarEnvio(UUID jornadaId, UUID etapaId) {
        exigirEtapaLiberada(jornadaId, etapaId);

        ProgressoEtapa progressoEtapa = progressoEtapaRepository
                .findByJornadaIdAndEtapaId(jornadaId, etapaId)
                .orElseGet(() -> new ProgressoEtapa(jornadaId, etapaId));
        progressoEtapa.registrarEnvio();
        progressoEtapaRepository.save(progressoEtapa);
        return ProgressoEtapaDTO.de(progressoEtapa);
    }

    /**
     * Recusa o envio quando a etapa ainda nao foi liberada pela sequencia da fase
     * (RF25). A checagem fica aqui, e nao no controller de submissao, porque este e o
     * unico caminho por onde passam os dois tipos de envio (texto e arquivos) — e
     * porque a mesma regra precisa valer para quem chamar a Facade amanha.
     *
     * Lanca ConflitoDeEstadoException com codigo ETAPA_BLOQUEADA: o handler central
     * traduz para 409 e publica o codigo no ProblemDetail, que e o contrato que a tela
     * usa para distinguir este 409 dos outros.
     */
    private void exigirEtapaLiberada(UUID jornadaId, UUID etapaId) {
        Etapa etapa = etapaRepository
                .findById(etapaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Etapa nao encontrada."));

        // A fase vem antes da etapa: nao adianta a etapa estar em ordem se o aluno nem
        // deveria enxergar a fase. Mesma regra que o detalhe da fase aplica (RF12).
        if (!desbloqueioDeFases.estaDesbloqueada(jornadaId, etapa.getFaseId())) {
            throw new ConflitoDeEstadoException(
                    "Esta producao pertence a uma fase que ainda nao foi liberada:"
                            + " conclua a fase anterior primeiro.",
                    "FASE_BLOQUEADA");
        }

        List<Etapa> etapasDaFase = etapaRepository.findByFaseIdOrderByOrdem(etapa.getFaseId());
        List<ProgressoEtapa> progressosDaJornada = progressoEtapaRepository.findByJornadaId(jornadaId);
        SequenciaDeEtapas sequencia = SequenciaDeEtapas.de(etapasDaFase, progressosDaJornada);

        if (!sequencia.liberada(etapaId)) {
            throw new ConflitoDeEstadoException(
                    "A etapa \"" + etapa.getNome()
                            + "\" ainda nao foi liberada: envie a producao da etapa anterior primeiro.",
                    "ETAPA_BLOQUEADA");
        }
    }

    /**
     * Registra a avaliacao do professor sobre uma etapa. Mesma propagacao REQUIRED do
     * registrarEnvio, pelo mesmo motivo (atomicidade com quem chamou via Facade).
     *
     * Este metodo NAO credita XP. Ate a migration V13 ele somava XP em jrn_jornada;
     * o XP passou a ser do modulo gamificacao (ADR-005), que reage a eventos. Aqui so
     * fica a mudanca de estado e, quando a aprovacao fecha a fase, a publicacao do
     * FaseConcluidaEvent. O parametro xpConclusaoEtapa continua na assinatura porque
     * ele viaja no SubmissaoAprovadaEvent que {@code submissao} publica.
     */
    @Transactional
    public ResultadoAvaliacaoDTO registrarAvaliacao(
            UUID jornadaId, UUID etapaId, DecisaoAvaliacao decisao, int xpConclusaoEtapa) {
        ProgressoEtapa progressoEtapa = progressoEtapaRepository
                .findByJornadaIdAndEtapaId(jornadaId, etapaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Progresso da etapa nao encontrado."));

        boolean primeiraAprovacao = false;
        if (decisao == DecisaoAvaliacao.APROVADO) {
            primeiraAprovacao = progressoEtapa.aprovar();
        } else {
            progressoEtapa.solicitarRevisao();
        }

        progressoEtapaRepository.save(progressoEtapa);

        if (decisao == DecisaoAvaliacao.APROVADO) {
            publicarSeAFaseFechou(jornadaId, etapaId);
        }
        return new ResultadoAvaliacaoDTO(progressoEtapa.getEstado().name(), primeiraAprovacao);
    }

    /**
     * Publica FaseConcluidaEvent se, depois desta aprovacao, todas as etapas
     * obrigatorias da fase estiverem APROVADA.
     *
     * Nao ha guarda de "primeira vez": pela regra 3 o aluno reabre uma etapa aprovada,
     * a fase deixa de estar completa e volta a ficar, e o evento sai de novo. Quem
     * escuta e que garante nao conceder XP nem emblema duas vezes — este modulo nao
     * sabe o que ja foi concedido do outro lado.
     */
    private void publicarSeAFaseFechou(UUID jornadaId, UUID etapaId) {
        Optional<Etapa> etapaAprovada = etapaRepository.findById(etapaId);
        if (etapaAprovada.isEmpty()) {
            return;
        }
        Optional<Fase> fase = faseRepository.findById(etapaAprovada.get().getFaseId());
        if (fase.isEmpty()) {
            return;
        }
        if (!todasAsEtapasObrigatoriasAprovadas(jornadaId, fase.get().getId())) {
            return;
        }

        FaseConcluidaEvent evento = new FaseConcluidaEvent(
                jornadaId,
                fase.get().getId(),
                fase.get().getOrdem(),
                fase.get().getNome(),
                fase.get().getXpConclusao(),
                Instant.now());
        eventPublisher.publishEvent(evento);
    }

    /**
     * Quem responde e SequenciaDeEtapas, o mesmo metodo que a trilha usa para o rotulo
     * CONCLUIDA. Esta conta ja foi escrita aqui a mao; passou a ser delegada para nao
     * existirem duas versoes da mesma regra — uma decidindo o emblema e outra decidindo
     * o que a tela mostra.
     */
    private boolean todasAsEtapasObrigatoriasAprovadas(UUID jornadaId, UUID faseId) {
        List<Etapa> etapasDaFase = etapaRepository.findByFaseIdOrderByOrdem(faseId);
        List<ProgressoEtapa> progressosDaJornada = progressoEtapaRepository.findByJornadaId(jornadaId);
        return SequenciaDeEtapas.de(etapasDaFase, progressosDaJornada).todasAsObrigatoriasAprovadas();
    }
}

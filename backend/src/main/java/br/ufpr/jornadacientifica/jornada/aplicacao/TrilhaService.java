package br.ufpr.jornadacientifica.jornada.aplicacao;

import br.ufpr.jornadacientifica.arquivo.api.ArquivoDTO;
import br.ufpr.jornadacientifica.comum.excecao.ConflitoDeEstadoException;
import br.ufpr.jornadacientifica.comum.excecao.RecursoNaoEncontradoException;
import br.ufpr.jornadacientifica.jornada.api.DetalheFaseDTO;
import br.ufpr.jornadacientifica.jornada.api.EtapaNaFaseDTO;
import br.ufpr.jornadacientifica.jornada.api.EtapaNaTrilhaDTO;
import br.ufpr.jornadacientifica.jornada.api.FaseNaTrilhaDTO;
import br.ufpr.jornadacientifica.jornada.api.JornadaDTO;
import br.ufpr.jornadacientifica.jornada.api.TrilhaDTO;
import br.ufpr.jornadacientifica.jornada.dominio.EstadoProgressoEtapa;
import br.ufpr.jornadacientifica.jornada.dominio.Etapa;
import br.ufpr.jornadacientifica.jornada.dominio.Fase;
import br.ufpr.jornadacientifica.jornada.dominio.Orientacao;
import br.ufpr.jornadacientifica.jornada.dominio.ProgressoEtapa;
import br.ufpr.jornadacientifica.jornada.dominio.SequenciaDeEtapas;
import br.ufpr.jornadacientifica.jornada.infra.EtapaRepository;
import br.ufpr.jornadacientifica.jornada.infra.FaseRepository;
import br.ufpr.jornadacientifica.jornada.infra.OrientacaoRepository;
import br.ufpr.jornadacientifica.jornada.infra.ProgressoEtapaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Monta as visoes de leitura do aluno: a trilha das 5 fases e o detalhe de uma fase.
 */
@Service
public class TrilhaService {

    private static final String ESTADO_FASE_NAO_INICIADA = "NAO_INICIADA";
    private static final String ESTADO_FASE_EM_ANDAMENTO = "EM_ANDAMENTO";
    private static final String ESTADO_FASE_CONCLUIDA = "CONCLUIDA";

    private final FaseRepository faseRepository;
    private final EtapaRepository etapaRepository;
    private final OrientacaoRepository orientacaoRepository;
    private final ProgressoEtapaRepository progressoEtapaRepository;
    private final JornadaService jornadaService;
    private final OrientacaoService orientacaoService;
    private final DesbloqueioDeFases desbloqueioDeFases;

    public TrilhaService(
            FaseRepository faseRepository,
            EtapaRepository etapaRepository,
            OrientacaoRepository orientacaoRepository,
            ProgressoEtapaRepository progressoEtapaRepository,
            JornadaService jornadaService,
            OrientacaoService orientacaoService,
            DesbloqueioDeFases desbloqueioDeFases) {
        this.faseRepository = faseRepository;
        this.etapaRepository = etapaRepository;
        this.orientacaoRepository = orientacaoRepository;
        this.progressoEtapaRepository = progressoEtapaRepository;
        this.jornadaService = jornadaService;
        this.orientacaoService = orientacaoService;
        this.desbloqueioDeFases = desbloqueioDeFases;
    }

    /**
     * Trilha completa do aluno: as 5 fases, cada uma com estado e progresso, mais a fase
     * que ele retoma agora (RF11). A fase atual sai de SequenciaDeFases, e nao de uma
     * conta feita aqui, para o dashboard nao precisar repetir a regra.
     */
    @Transactional
    public TrilhaDTO obterTrilha(UUID alunoId) {
        JornadaDTO jornada = jornadaService.obterOuIniciarJornada(alunoId);
        List<ProgressoEtapa> progressosDaJornada = carregarProgressosDaJornada(jornada.id());

        List<Fase> fases = faseRepository.findAllByOrderByOrdem();
        List<FaseNaTrilhaDTO> fasesNaTrilha = new ArrayList<>();
        for (Fase fase : fases) {
            fasesNaTrilha.add(montarFaseNaTrilha(jornada.id(), fase, progressosDaJornada));
        }

        UUID faseAtualId = SequenciaDeFases.de(fasesNaTrilha).faseAtual();
        return new TrilhaDTO(jornada.id(), faseAtualId, fasesNaTrilha);
    }

    /** Detalhe de uma fase: orientacao do professor, etapas com estado e progresso. */
    @Transactional
    public DetalheFaseDTO obterDetalheDaFase(UUID alunoId, UUID faseId) {
        Fase fase = faseRepository.findById(faseId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Fase nao encontrada."));

        JornadaDTO jornada = jornadaService.obterOuIniciarJornada(alunoId);

        // Antes de montar qualquer coisa: fase fechada nao entrega conteudo nenhum. Sem
        // esta guarda o bloqueio viveria so no clique do dashboard, e bastava digitar a
        // URL para ler a orientacao e os enunciados de uma fase que o aluno nao abriu.
        if (!desbloqueioDeFases.estaDesbloqueada(jornada.id(), fase)) {
            throw new ConflitoDeEstadoException(
                    "A fase \"" + fase.getNome()
                            + "\" ainda nao foi liberada: conclua a fase anterior primeiro.",
                    "FASE_BLOQUEADA");
        }

        List<ProgressoEtapa> progressosDaJornada = carregarProgressosDaJornada(jornada.id());

        List<Etapa> etapas = etapaRepository.findByFaseIdOrderByOrdem(faseId);
        SequenciaDeEtapas sequencia = SequenciaDeEtapas.de(etapas, progressosDaJornada);

        List<EtapaNaFaseDTO> etapasNaFase = new ArrayList<>();
        int aprovadas = 0;
        for (Etapa etapa : etapas) {
            EstadoProgressoEtapa estado = sequencia.estadoDe(etapa.getId());
            if (estado == EstadoProgressoEtapa.APROVADA) {
                aprovadas++;
            }
            etapasNaFase.add(montarEtapaNaFase(etapa, estado, sequencia.liberada(etapa.getId())));
        }

        Optional<Orientacao> orientacao = orientacaoRepository.findByFaseId(faseId);
        String textoOrientacao = orientacao.map(Orientacao::getTexto).orElse(null);
        List<ArquivoDTO> anexos = orientacaoService.listarAnexos(faseId);

        // desbloqueada e sempre true aqui: a fase fechada foi recusada la em cima. O campo
        // continua no DTO porque a tela ja o consome e porque ele descreve o recurso
        // devolvido — nao porque possa ser false neste caminho.
        return new DetalheFaseDTO(
                fase.getId(),
                fase.getOrdem(),
                fase.getNome(),
                fase.getDescricao(),
                fase.getTempoEstimadoMinutos(),
                fase.getXpConclusao(),
                true,
                textoOrientacao,
                anexos,
                etapasNaFase,
                etapas.size(),
                aprovadas,
                sequencia.etapaAtual());
    }

    /**
     * Carrega o progresso do aluno numa unica consulta. Sem isso, a montagem da trilha
     * faria uma consulta por etapa (problema N+1). Traz o progresso da jornada inteira,
     * de todas as fases; cada SequenciaDeEtapas ignora o que nao e da fase dela.
     */
    private List<ProgressoEtapa> carregarProgressosDaJornada(UUID jornadaId) {
        return progressoEtapaRepository.findByJornadaId(jornadaId);
    }

    private FaseNaTrilhaDTO montarFaseNaTrilha(
            UUID jornadaId, Fase fase, List<ProgressoEtapa> progressosDaJornada) {
        List<Etapa> etapas = etapaRepository.findByFaseIdOrderByOrdem(fase.getId());
        SequenciaDeEtapas sequencia = SequenciaDeEtapas.de(etapas, progressosDaJornada);

        boolean desbloqueada = desbloqueioDeFases.estaDesbloqueada(jornadaId, fase);

        int aprovadas = 0;
        int iniciadas = 0;
        List<EtapaNaTrilhaDTO> etapasNaTrilha = new ArrayList<>();
        for (Etapa etapa : etapas) {
            EstadoProgressoEtapa estado = sequencia.estadoDe(etapa.getId());
            if (estado == EstadoProgressoEtapa.APROVADA) {
                aprovadas++;
            }
            if (estado != EstadoProgressoEtapa.NAO_INICIADA) {
                iniciadas++;
            }
            // Fase fechada vai sem a lista: o que ha dentro dela so aparece depois que
            // ela abre (mesma regra do obterDetalheDaFase). As contagens continuam,
            // porque o card da fase bloqueada nao as mostra de todo modo.
            if (desbloqueada) {
                etapasNaTrilha.add(new EtapaNaTrilhaDTO(
                        etapa.getId(), etapa.getOrdem(), etapa.getNome(), estado.name()));
            }
        }

        return new FaseNaTrilhaDTO(
                fase.getId(),
                fase.getOrdem(),
                fase.getNome(),
                fase.getDescricao(),
                fase.getTempoEstimadoMinutos(),
                fase.getXpConclusao(),
                desbloqueada,
                estadoDaFase(sequencia, iniciadas),
                etapas.size(),
                aprovadas,
                etapasNaTrilha);
    }

    /**
     * Quem decide se a fase esta concluida e SequenciaDeEtapas — o mesmo metodo que
     * ProgressoEtapaService consulta antes de publicar o FaseConcluidaEvent. Antes esta
     * conta era reescrita aqui, e reescrita significa duas regras que podem divergir: a
     * tela diria "concluida" numa situacao em que o emblema nao foi concedido.
     *
     * Note que a trilha usa "aprovadas AGORA", e nao "ja aprovadas": uma fase com etapa
     * reaberta deixa de aparecer como concluida (o aluno esta mexendo nela de novo),
     * mesmo que a fase seguinte continue aberta. Sao perguntas diferentes de proposito.
     */
    private String estadoDaFase(SequenciaDeEtapas sequencia, int iniciadas) {
        if (sequencia.todasAsObrigatoriasAprovadas()) {
            return ESTADO_FASE_CONCLUIDA;
        }
        if (iniciadas > 0) {
            return ESTADO_FASE_EM_ANDAMENTO;
        }
        return ESTADO_FASE_NAO_INICIADA;
    }

    private EtapaNaFaseDTO montarEtapaNaFase(Etapa etapa, EstadoProgressoEtapa estado, boolean desbloqueada) {
        return new EtapaNaFaseDTO(
                etapa.getId(),
                etapa.getOrdem(),
                etapa.getNome(),
                etapa.getEnunciado(),
                etapa.getDicas(),
                etapa.getTipoProducao().name(),
                etapa.getTamanhoMinimo(),
                etapa.getTamanhoMaximo(),
                etapa.getXpConclusao(),
                estado.name(),
                desbloqueada);
    }

}

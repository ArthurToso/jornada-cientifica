package br.ufpr.jornadacientifica.jornada.aplicacao;

import br.ufpr.jornadacientifica.arquivo.ArquivoFacade;
import br.ufpr.jornadacientifica.arquivo.api.ArquivoDTO;
import br.ufpr.jornadacientifica.comum.excecao.RecursoNaoEncontradoException;
import br.ufpr.jornadacientifica.jornada.api.DetalheFaseDTO;
import br.ufpr.jornadacientifica.jornada.api.EtapaNaFaseDTO;
import br.ufpr.jornadacientifica.jornada.api.FaseNaTrilhaDTO;
import br.ufpr.jornadacientifica.jornada.api.JornadaDTO;
import br.ufpr.jornadacientifica.jornada.api.TrilhaDTO;
import br.ufpr.jornadacientifica.jornada.dominio.EstadoProgressoEtapa;
import br.ufpr.jornadacientifica.jornada.dominio.Etapa;
import br.ufpr.jornadacientifica.jornada.dominio.Fase;
import br.ufpr.jornadacientifica.jornada.dominio.Orientacao;
import br.ufpr.jornadacientifica.jornada.dominio.ProgressoEtapa;
import br.ufpr.jornadacientifica.jornada.infra.EtapaRepository;
import br.ufpr.jornadacientifica.jornada.infra.FaseRepository;
import br.ufpr.jornadacientifica.jornada.infra.OrientacaoRepository;
import br.ufpr.jornadacientifica.jornada.infra.ProgressoEtapaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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
    private final ArquivoFacade arquivoFacade;

    public TrilhaService(
            FaseRepository faseRepository,
            EtapaRepository etapaRepository,
            OrientacaoRepository orientacaoRepository,
            ProgressoEtapaRepository progressoEtapaRepository,
            JornadaService jornadaService,
            ArquivoFacade arquivoFacade) {
        this.faseRepository = faseRepository;
        this.etapaRepository = etapaRepository;
        this.orientacaoRepository = orientacaoRepository;
        this.progressoEtapaRepository = progressoEtapaRepository;
        this.jornadaService = jornadaService;
        this.arquivoFacade = arquivoFacade;
    }

    /** Trilha completa do aluno: as 5 fases, cada uma com estado e progresso. */
    @Transactional
    public TrilhaDTO obterTrilha(UUID alunoId) {
        JornadaDTO jornada = jornadaService.obterOuIniciarJornada(alunoId);
        Map<UUID, EstadoProgressoEtapa> estadoPorEtapa = carregarEstadosDaJornada(jornada.id());

        List<Fase> fases = faseRepository.findAllByOrderByOrdem();
        List<FaseNaTrilhaDTO> fasesNaTrilha = new ArrayList<>();
        for (Fase fase : fases) {
            fasesNaTrilha.add(montarFaseNaTrilha(fase, estadoPorEtapa));
        }

        return new TrilhaDTO(jornada.id(), jornada.xpTotal(), fasesNaTrilha);
    }

    /** Detalhe de uma fase: orientacao do professor, etapas com estado e progresso. */
    @Transactional
    public DetalheFaseDTO obterDetalheDaFase(UUID alunoId, UUID faseId) {
        Fase fase = faseRepository.findById(faseId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Fase nao encontrada."));

        JornadaDTO jornada = jornadaService.obterOuIniciarJornada(alunoId);
        Map<UUID, EstadoProgressoEtapa> estadoPorEtapa = carregarEstadosDaJornada(jornada.id());

        List<Etapa> etapas = etapaRepository.findByFaseIdOrderByOrdem(faseId);
        List<EtapaNaFaseDTO> etapasNaFase = new ArrayList<>();
        int aprovadas = 0;
        for (Etapa etapa : etapas) {
            EstadoProgressoEtapa estado = estadoDaEtapa(estadoPorEtapa, etapa.getId());
            if (estado == EstadoProgressoEtapa.APROVADA) {
                aprovadas++;
            }
            etapasNaFase.add(montarEtapaNaFase(etapa, estado));
        }

        Optional<Orientacao> orientacao = orientacaoRepository.findByFaseId(faseId);
        String textoOrientacao = orientacao.map(Orientacao::getTexto).orElse(null);
        ArquivoDTO anexo = buscarAnexo(orientacao);

        return new DetalheFaseDTO(
                fase.getId(),
                fase.getOrdem(),
                fase.getNome(),
                fase.getDescricao(),
                fase.getTempoEstimadoMinutos(),
                fase.getXpConclusao(),
                estaDesbloqueada(fase),
                textoOrientacao,
                anexo,
                etapasNaFase,
                etapas.size(),
                aprovadas);
    }

    /**
     * Regra de desbloqueio desta semana: so a Fase 1 esta aberta. O desbloqueio
     * sequencial de verdade (liberar a fase seguinte quando todas as etapas da anterior
     * forem aprovadas) ainda nao foi implementado — as fases 2 a 5 nem tem etapas
     * cadastradas.
     */
    private boolean estaDesbloqueada(Fase fase) {
        return fase.getOrdem() == 1;
    }

    /**
     * Carrega o progresso do aluno numa unica consulta e indexa por etapa. Sem isso, a
     * montagem da trilha faria uma consulta por etapa (problema N+1).
     */
    private Map<UUID, EstadoProgressoEtapa> carregarEstadosDaJornada(UUID jornadaId) {
        List<ProgressoEtapa> progressos = progressoEtapaRepository.findByJornadaId(jornadaId);
        Map<UUID, EstadoProgressoEtapa> estadoPorEtapa = new HashMap<>();
        for (ProgressoEtapa progresso : progressos) {
            estadoPorEtapa.put(progresso.getEtapaId(), progresso.getEstado());
        }
        return estadoPorEtapa;
    }

    /**
     * Ausencia de linha de ProgressoEtapa significa NAO_INICIADA — a linha so nasce no
     * primeiro envio do aluno (criacao preguicosa).
     */
    private EstadoProgressoEtapa estadoDaEtapa(Map<UUID, EstadoProgressoEtapa> estadoPorEtapa, UUID etapaId) {
        EstadoProgressoEtapa estado = estadoPorEtapa.get(etapaId);
        if (estado == null) {
            return EstadoProgressoEtapa.NAO_INICIADA;
        }
        return estado;
    }

    private FaseNaTrilhaDTO montarFaseNaTrilha(Fase fase, Map<UUID, EstadoProgressoEtapa> estadoPorEtapa) {
        List<Etapa> etapas = etapaRepository.findByFaseIdOrderByOrdem(fase.getId());

        int aprovadas = 0;
        int iniciadas = 0;
        for (Etapa etapa : etapas) {
            EstadoProgressoEtapa estado = estadoDaEtapa(estadoPorEtapa, etapa.getId());
            if (estado == EstadoProgressoEtapa.APROVADA) {
                aprovadas++;
            }
            if (estado != EstadoProgressoEtapa.NAO_INICIADA) {
                iniciadas++;
            }
        }

        return new FaseNaTrilhaDTO(
                fase.getId(),
                fase.getOrdem(),
                fase.getNome(),
                fase.getDescricao(),
                fase.getTempoEstimadoMinutos(),
                fase.getXpConclusao(),
                estaDesbloqueada(fase),
                estadoDaFase(etapas.size(), iniciadas, aprovadas),
                etapas.size(),
                aprovadas);
    }

    private String estadoDaFase(int totalEtapas, int iniciadas, int aprovadas) {
        if (totalEtapas > 0 && aprovadas == totalEtapas) {
            return ESTADO_FASE_CONCLUIDA;
        }
        if (iniciadas > 0) {
            return ESTADO_FASE_EM_ANDAMENTO;
        }
        return ESTADO_FASE_NAO_INICIADA;
    }

    private EtapaNaFaseDTO montarEtapaNaFase(Etapa etapa, EstadoProgressoEtapa estado) {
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
                estado.name());
    }

    private ArquivoDTO buscarAnexo(Optional<Orientacao> orientacao) {
        if (orientacao.isEmpty() || orientacao.get().getAnexoArquivoId() == null) {
            return null;
        }
        return arquivoFacade.obterMetadado(orientacao.get().getAnexoArquivoId()).orElse(null);
    }
}

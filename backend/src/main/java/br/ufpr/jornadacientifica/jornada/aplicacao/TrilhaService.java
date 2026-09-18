package br.ufpr.jornadacientifica.jornada.aplicacao;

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

    public TrilhaService(
            FaseRepository faseRepository,
            EtapaRepository etapaRepository,
            OrientacaoRepository orientacaoRepository,
            ProgressoEtapaRepository progressoEtapaRepository,
            JornadaService jornadaService,
            OrientacaoService orientacaoService) {
        this.faseRepository = faseRepository;
        this.etapaRepository = etapaRepository;
        this.orientacaoRepository = orientacaoRepository;
        this.progressoEtapaRepository = progressoEtapaRepository;
        this.jornadaService = jornadaService;
        this.orientacaoService = orientacaoService;
    }

    /** Trilha completa do aluno: as 5 fases, cada uma com estado e progresso. */
    @Transactional
    public TrilhaDTO obterTrilha(UUID alunoId) {
        JornadaDTO jornada = jornadaService.obterOuIniciarJornada(alunoId);
        List<ProgressoEtapa> progressosDaJornada = carregarProgressosDaJornada(jornada.id());

        List<Fase> fases = faseRepository.findAllByOrderByOrdem();
        List<FaseNaTrilhaDTO> fasesNaTrilha = new ArrayList<>();
        for (Fase fase : fases) {
            fasesNaTrilha.add(montarFaseNaTrilha(fase, progressosDaJornada));
        }

        return new TrilhaDTO(jornada.id(), fasesNaTrilha);
    }

    /** Detalhe de uma fase: orientacao do professor, etapas com estado e progresso. */
    @Transactional
    public DetalheFaseDTO obterDetalheDaFase(UUID alunoId, UUID faseId) {
        Fase fase = faseRepository.findById(faseId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Fase nao encontrada."));

        JornadaDTO jornada = jornadaService.obterOuIniciarJornada(alunoId);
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

        return new DetalheFaseDTO(
                fase.getId(),
                fase.getOrdem(),
                fase.getNome(),
                fase.getDescricao(),
                fase.getTempoEstimadoMinutos(),
                fase.getXpConclusao(),
                estaDesbloqueada(fase),
                textoOrientacao,
                anexos,
                etapasNaFase,
                etapas.size(),
                aprovadas,
                sequencia.etapaAtual());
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
     * Carrega o progresso do aluno numa unica consulta. Sem isso, a montagem da trilha
     * faria uma consulta por etapa (problema N+1). Traz o progresso da jornada inteira,
     * de todas as fases; cada SequenciaDeEtapas ignora o que nao e da fase dela.
     */
    private List<ProgressoEtapa> carregarProgressosDaJornada(UUID jornadaId) {
        return progressoEtapaRepository.findByJornadaId(jornadaId);
    }

    private FaseNaTrilhaDTO montarFaseNaTrilha(Fase fase, List<ProgressoEtapa> progressosDaJornada) {
        List<Etapa> etapas = etapaRepository.findByFaseIdOrderByOrdem(fase.getId());
        SequenciaDeEtapas sequencia = SequenciaDeEtapas.de(etapas, progressosDaJornada);

        int aprovadas = 0;
        int iniciadas = 0;
        int obrigatorias = 0;
        int obrigatoriasAprovadas = 0;
        for (Etapa etapa : etapas) {
            EstadoProgressoEtapa estado = sequencia.estadoDe(etapa.getId());
            if (estado == EstadoProgressoEtapa.APROVADA) {
                aprovadas++;
            }
            if (estado != EstadoProgressoEtapa.NAO_INICIADA) {
                iniciadas++;
            }
            if (etapa.isObrigatoria()) {
                obrigatorias++;
                if (estado == EstadoProgressoEtapa.APROVADA) {
                    obrigatoriasAprovadas++;
                }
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
                estadoDaFase(obrigatorias, obrigatoriasAprovadas, iniciadas),
                etapas.size(),
                aprovadas);
    }

    /**
     * So as etapas OBRIGATORIAS decidem se a fase esta concluida, exatamente como em
     * ProgressoEtapaService.todasAsEtapasObrigatoriasAprovadas — que e quem publica o
     * FaseConcluidaEvent. Antes esta conta usava o total de etapas: como hoje toda
     * etapa nasce obrigatoria os dois numeros coincidem, mas na primeira etapa opcional
     * cadastrada a tela diria "concluida" sem que o emblema tivesse sido concedido.
     *
     * Fase sem etapa obrigatoria nenhuma (as fases 3 a 5, ainda sem catalogo) nao conta
     * como concluida — senao nasceriam completas.
     */
    private String estadoDaFase(int obrigatorias, int obrigatoriasAprovadas, int iniciadas) {
        if (obrigatorias > 0 && obrigatoriasAprovadas == obrigatorias) {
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

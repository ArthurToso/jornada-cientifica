package br.ufpr.jornadacientifica.jornada.aplicacao;

import br.ufpr.jornadacientifica.comum.excecao.RecursoNaoEncontradoException;
import br.ufpr.jornadacientifica.comum.excecao.RequisicaoInvalidaException;
import br.ufpr.jornadacientifica.jornada.api.DicasDaEtapaRequest;
import br.ufpr.jornadacientifica.jornada.api.EtapaDoCatalogoDTO;
import br.ufpr.jornadacientifica.jornada.api.FaseApresentadaDTO;
import br.ufpr.jornadacientifica.jornada.api.FaseParaProfessorDTO;
import br.ufpr.jornadacientifica.jornada.api.FaseResumoDTO;
import br.ufpr.jornadacientifica.jornada.api.NomeDaEtapaRequest;
import br.ufpr.jornadacientifica.jornada.dominio.Etapa;
import br.ufpr.jornadacientifica.jornada.dominio.Fase;
import br.ufpr.jornadacientifica.jornada.dominio.Orientacao;
import br.ufpr.jornadacientifica.jornada.infra.EtapaRepository;
import br.ufpr.jornadacientifica.jornada.infra.FaseRepository;
import br.ufpr.jornadacientifica.jornada.infra.OrientacaoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Catalogo de fases sem aluno no contexto: a visao do professor, com a orientacao ja
 * publicada em cada uma, e a apresentacao publica da tela de cadastro.
 *
 * Separado de {@link TrilhaService} de proposito: a trilha e sempre relativa a um
 * aluno (estado da etapa, XP, desbloqueio), e aqui nao existe aluno no contexto.
 * Misturar os dois obrigaria a inventar um aluno para o professor consultar o proprio
 * material.
 */
@Service
public class CatalogoDeFasesService {

    private final FaseRepository faseRepository;
    private final EtapaRepository etapaRepository;
    private final OrientacaoRepository orientacaoRepository;
    private final OrientacaoService orientacaoService;

    public CatalogoDeFasesService(
            FaseRepository faseRepository,
            EtapaRepository etapaRepository,
            OrientacaoRepository orientacaoRepository,
            OrientacaoService orientacaoService) {
        this.faseRepository = faseRepository;
        this.etapaRepository = etapaRepository;
        this.orientacaoRepository = orientacaoRepository;
        this.orientacaoService = orientacaoService;
    }

    /** A fase existe no catalogo? Resposta sim/nao para outro modulo (JC0080). */
    @Transactional(readOnly = true)
    public boolean existeFase(UUID faseId) {
        return faseRepository.existsById(faseId);
    }

    /** Ordem e nome de uma fase, para outro modulo escrever sobre ela (JC0088). */
    @Transactional(readOnly = true)
    public Optional<FaseResumoDTO> obterResumo(UUID faseId) {
        return faseRepository.findById(faseId)
                .map(fase -> new FaseResumoDTO(fase.getId(), fase.getOrdem(), fase.getNome()));
    }

    /** As fases sem carregar orientacoes ou progresso, para filtros de outros modulos. */
    @Transactional(readOnly = true)
    public List<FaseResumoDTO> listarResumos() {
        List<FaseResumoDTO> resultado = new ArrayList<>();
        for (Fase fase : faseRepository.findAllByOrderByOrdem()) {
            resultado.add(new FaseResumoDTO(fase.getId(), fase.getOrdem(), fase.getNome()));
        }
        return resultado;
    }

    /** As 5 fases na ordem, cada uma com a orientacao publicada (se houver). */
    @Transactional(readOnly = true)
    public List<FaseParaProfessorDTO> listar() {
        List<Fase> fases = faseRepository.findAllByOrderByOrdem();
        List<FaseParaProfessorDTO> resultado = new ArrayList<>();
        for (Fase fase : fases) {
            resultado.add(montar(fase));
        }
        return resultado;
    }

    /**
     * Troca o nome da fase e, se vierem, o de etapas dela (RF90). Etapa que nao veio na
     * lista fica como esta.
     *
     * Nao ha save(): a fase e as etapas foram lidas nesta transacao, e o JPA grava a
     * mudanca sozinho no commit (dirty checking). Se uma etapa nao for desta fase, a
     * excecao desfaz tudo, inclusive o nome da fase ja trocado acima: ou muda tudo,
     * ou nada.
     */
    @Transactional
    public FaseParaProfessorDTO renomear(UUID faseId, String nomeDaFase, List<NomeDaEtapaRequest> nomesDasEtapas) {
        Fase fase = faseRepository.findById(faseId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Fase nao encontrada."));
        fase.renomear(nomeDaFase);

        List<Etapa> etapasDaFase = etapaRepository.findByFaseIdOrderByOrdem(faseId);
        for (NomeDaEtapaRequest pedido : nomesDasEtapas) {
            Etapa etapa = etapaDaFase(etapasDaFase, pedido.etapaId());
            etapa.renomear(pedido.nome());
        }
        return montar(fase);
    }

    /**
     * Troca as dicas das etapas que vieram (RF22, JC0134). Etapa que nao veio na lista
     * fica como esta; dica em branco deixa a etapa sem dicas.
     *
     * Mesma transacao e mesmo "ou tudo, ou nada" de {@link #renomear}: sem save(), o JPA
     * grava no commit, e uma etapa de outra fase desfaz as trocas ja feitas.
     */
    @Transactional
    public FaseParaProfessorDTO alterarDicas(UUID faseId, List<DicasDaEtapaRequest> dicasDasEtapas) {
        Fase fase = faseRepository.findById(faseId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Fase nao encontrada."));

        List<Etapa> etapasDaFase = etapaRepository.findByFaseIdOrderByOrdem(faseId);
        for (DicasDaEtapaRequest pedido : dicasDasEtapas) {
            Etapa etapa = etapaDaFase(etapasDaFase, pedido.etapaId());
            etapa.alterarDicas(pedido.dicas());
        }
        return montar(fase);
    }

    private Etapa etapaDaFase(List<Etapa> etapasDaFase, UUID etapaId) {
        for (Etapa etapa : etapasDaFase) {
            if (etapa.getId().equals(etapaId)) {
                return etapa;
            }
        }
        throw new RequisicaoInvalidaException("A etapa " + etapaId + " nao pertence a esta fase.");
    }

    /** As fases na ordem, so com nome e nomes das etapas, para quem ainda nao tem conta. */
    @Transactional(readOnly = true)
    public List<FaseApresentadaDTO> listarParaApresentacao() {
        List<Fase> fases = faseRepository.findAllByOrderByOrdem();
        List<FaseApresentadaDTO> resultado = new ArrayList<>();
        for (Fase fase : fases) {
            resultado.add(new FaseApresentadaDTO(fase.getOrdem(), fase.getNome(), nomesDasEtapas(fase)));
        }
        return resultado;
    }

    private List<String> nomesDasEtapas(Fase fase) {
        List<Etapa> etapas = etapaRepository.findByFaseIdOrderByOrdem(fase.getId());
        List<String> nomes = new ArrayList<>();
        for (Etapa etapa : etapas) {
            nomes.add(etapa.getNome());
        }
        return nomes;
    }

    private FaseParaProfessorDTO montar(Fase fase) {
        Optional<Orientacao> orientacao = orientacaoRepository.findByFaseId(fase.getId());
        List<Etapa> etapas = etapaRepository.findByFaseIdOrderByOrdem(fase.getId());
        List<EtapaDoCatalogoDTO> etapasDTO = new ArrayList<>();
        for (Etapa etapa : etapas) {
            etapasDTO.add(new EtapaDoCatalogoDTO(etapa.getId(), etapa.getOrdem(), etapa.getNome(), etapa.getDicas()));
        }

        return new FaseParaProfessorDTO(
                fase.getId(),
                fase.getOrdem(),
                fase.getNome(),
                fase.getDescricao(),
                fase.getTempoEstimadoMinutos(),
                fase.getXpConclusao(),
                etapas.size(),
                orientacao.map(Orientacao::getTexto).orElse(null),
                orientacaoService.listarAnexos(fase.getId()),
                orientacao.map(Orientacao::getAtualizadaEm).orElse(null),
                etapasDTO);
    }

}

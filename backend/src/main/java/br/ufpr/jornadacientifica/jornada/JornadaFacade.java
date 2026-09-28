package br.ufpr.jornadacientifica.jornada;

import br.ufpr.jornadacientifica.jornada.api.DecisaoAvaliacao;
import br.ufpr.jornadacientifica.jornada.api.EtapaDTO;
import br.ufpr.jornadacientifica.jornada.api.EtapaEmAnaliseDTO;
import br.ufpr.jornadacientifica.jornada.api.FaseResumoDTO;
import br.ufpr.jornadacientifica.jornada.api.JornadaDTO;
import br.ufpr.jornadacientifica.jornada.api.ProgressoEtapaDTO;
import br.ufpr.jornadacientifica.jornada.api.ResultadoAvaliacaoDTO;
import br.ufpr.jornadacientifica.jornada.aplicacao.CatalogoDeFasesService;
import br.ufpr.jornadacientifica.jornada.aplicacao.EtapaService;
import br.ufpr.jornadacientifica.jornada.aplicacao.JornadaService;
import br.ufpr.jornadacientifica.jornada.aplicacao.ProgressoEtapaService;
import br.ufpr.jornadacientifica.jornada.aplicacao.TrilhaService;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Unico ponto de entrada do modulo {@code jornada} para os demais modulos. O modulo
 * {@code submissao} chama obterEtapa antes de aceitar uma submissao (valida
 * tipoProducao/tamanhos), registrarEnvio ao criar uma Submissao e registrarAvaliacao ao
 * criar um Feedback — sempre de dentro da mesma transacao @Transactional de quem
 * chama, para manter o estado da etapa sempre consistente com o que a causou.
 */
@Component
public class JornadaFacade {

    private final JornadaService jornadaService;
    private final ProgressoEtapaService progressoEtapaService;
    private final EtapaService etapaService;
    private final CatalogoDeFasesService catalogoDeFasesService;
    private final TrilhaService trilhaService;

    public JornadaFacade(
            JornadaService jornadaService,
            ProgressoEtapaService progressoEtapaService,
            EtapaService etapaService,
            CatalogoDeFasesService catalogoDeFasesService,
            TrilhaService trilhaService) {
        this.jornadaService = jornadaService;
        this.progressoEtapaService = progressoEtapaService;
        this.etapaService = etapaService;
        this.catalogoDeFasesService = catalogoDeFasesService;
        this.trilhaService = trilhaService;
    }

    public JornadaDTO obterOuIniciarJornada(UUID alunoId) {
        return jornadaService.obterOuIniciarJornada(alunoId);
    }

    /** A jornada pelo id, com o alunoId dono dela; vazio se o id nao existe. */
    public Optional<JornadaDTO> obterJornadaPorId(UUID jornadaId) {
        return jornadaService.obterJornadaPorId(jornadaId);
    }

    /**
     * A fase existe no catalogo? So sim ou nao, sem DTO de fase: a gamificacao so
     * precisa conferir a fase escolhida para um beneficio (JC0080, ADR-009 secao 3).
     */
    public boolean existeFase(UUID faseId) {
        return catalogoDeFasesService.existeFase(faseId);
    }

    /** Ordem e nome da fase; vazio se o id nao existe. A gamificacao usa na mensagem de resgate (JC0088). */
    public Optional<FaseResumoDTO> obterResumoDaFase(UUID faseId) {
        return catalogoDeFasesService.obterResumo(faseId);
    }

    public List<FaseResumoDTO> listarResumosDasFases() {
        return catalogoDeFasesService.listarResumos();
    }

    public Optional<UUID> obterFaseAtualDoAluno(UUID alunoId) {
        return Optional.ofNullable(trilhaService.obterTrilha(alunoId).faseAtualId());
    }

    public Optional<EtapaDTO> obterEtapa(UUID etapaId) {
        return etapaService.obterEtapa(etapaId);
    }

    /** Etapas de uma fase pela ordem dela (1 a 5) — ver EtapaService.listarEtapasDaFase. */
    public List<EtapaDTO> listarEtapasDaFase(int ordemDaFase) {
        return etapaService.listarEtapasDaFase(ordemDaFase);
    }

    public ProgressoEtapaDTO registrarEnvio(UUID jornadaId, UUID etapaId) {
        return progressoEtapaService.registrarEnvio(jornadaId, etapaId);
    }

    /** Etapas aguardando parecer, as que esperam ha mais tempo primeiro. */
    public List<EtapaEmAnaliseDTO> listarEtapasEmAnalise() {
        return progressoEtapaService.listarEtapasEmAnalise();
    }

    public ResultadoAvaliacaoDTO registrarAvaliacao(
            UUID jornadaId, UUID etapaId, DecisaoAvaliacao decisao, int xpConclusaoEtapa) {
        return progressoEtapaService.registrarAvaliacao(jornadaId, etapaId, decisao, xpConclusaoEtapa);
    }
}

package br.ufpr.jornadacientifica.jornada;

import br.ufpr.jornadacientifica.jornada.api.DecisaoAvaliacao;
import br.ufpr.jornadacientifica.jornada.api.EtapaDTO;
import br.ufpr.jornadacientifica.jornada.api.EtapaEmAnaliseDTO;
import br.ufpr.jornadacientifica.jornada.api.JornadaDTO;
import br.ufpr.jornadacientifica.jornada.api.ProgressoEtapaDTO;
import br.ufpr.jornadacientifica.jornada.api.ResultadoAvaliacaoDTO;
import br.ufpr.jornadacientifica.jornada.aplicacao.EtapaService;
import br.ufpr.jornadacientifica.jornada.aplicacao.JornadaService;
import br.ufpr.jornadacientifica.jornada.aplicacao.ProgressoEtapaService;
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

    public JornadaFacade(
            JornadaService jornadaService, ProgressoEtapaService progressoEtapaService, EtapaService etapaService) {
        this.jornadaService = jornadaService;
        this.progressoEtapaService = progressoEtapaService;
        this.etapaService = etapaService;
    }

    public JornadaDTO obterOuIniciarJornada(UUID alunoId) {
        return jornadaService.obterOuIniciarJornada(alunoId);
    }

    /** A jornada pelo id, com o alunoId dono dela; vazio se o id nao existe. */
    public Optional<JornadaDTO> obterJornadaPorId(UUID jornadaId) {
        return jornadaService.obterJornadaPorId(jornadaId);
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

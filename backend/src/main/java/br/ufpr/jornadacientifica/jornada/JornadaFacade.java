package br.ufpr.jornadacientifica.jornada;

import br.ufpr.jornadacientifica.jornada.api.DecisaoAvaliacao;
import br.ufpr.jornadacientifica.jornada.api.JornadaDTO;
import br.ufpr.jornadacientifica.jornada.api.ProgressoEtapaDTO;
import br.ufpr.jornadacientifica.jornada.api.ResultadoAvaliacaoDTO;
import br.ufpr.jornadacientifica.jornada.aplicacao.JornadaService;
import br.ufpr.jornadacientifica.jornada.aplicacao.ProgressoEtapaService;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Unico ponto de entrada do modulo {@code jornada} para os demais modulos. O modulo
 * {@code submissao} (proxima fatia) chama registrarEnvio ao criar uma Submissao e
 * registrarAvaliacao ao criar um Feedback — sempre de dentro da mesma transacao
 * @Transactional de quem chama, para manter o estado da etapa sempre consistente com
 * o que a causou.
 */
@Component
public class JornadaFacade {

    private final JornadaService jornadaService;
    private final ProgressoEtapaService progressoEtapaService;

    public JornadaFacade(JornadaService jornadaService, ProgressoEtapaService progressoEtapaService) {
        this.jornadaService = jornadaService;
        this.progressoEtapaService = progressoEtapaService;
    }

    public JornadaDTO obterOuIniciarJornada(UUID alunoId) {
        return jornadaService.obterOuIniciarJornada(alunoId);
    }

    public ProgressoEtapaDTO registrarEnvio(UUID jornadaId, UUID etapaId) {
        return progressoEtapaService.registrarEnvio(jornadaId, etapaId);
    }

    public ResultadoAvaliacaoDTO registrarAvaliacao(
            UUID jornadaId, UUID etapaId, DecisaoAvaliacao decisao, int xpConclusaoEtapa) {
        return progressoEtapaService.registrarAvaliacao(jornadaId, etapaId, decisao, xpConclusaoEtapa);
    }
}

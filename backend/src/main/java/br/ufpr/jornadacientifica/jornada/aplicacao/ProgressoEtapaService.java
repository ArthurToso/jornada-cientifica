package br.ufpr.jornadacientifica.jornada.aplicacao;

import br.ufpr.jornadacientifica.comum.excecao.RecursoNaoEncontradoException;
import br.ufpr.jornadacientifica.jornada.api.DecisaoAvaliacao;
import br.ufpr.jornadacientifica.jornada.api.ProgressoEtapaDTO;
import br.ufpr.jornadacientifica.jornada.api.ResultadoAvaliacaoDTO;
import br.ufpr.jornadacientifica.jornada.dominio.Jornada;
import br.ufpr.jornadacientifica.jornada.dominio.ProgressoEtapa;
import br.ufpr.jornadacientifica.jornada.infra.JornadaRepository;
import br.ufpr.jornadacientifica.jornada.infra.ProgressoEtapaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class ProgressoEtapaService {

    private final ProgressoEtapaRepository progressoEtapaRepository;
    private final JornadaRepository jornadaRepository;

    public ProgressoEtapaService(
            ProgressoEtapaRepository progressoEtapaRepository, JornadaRepository jornadaRepository) {
        this.progressoEtapaRepository = progressoEtapaRepository;
        this.jornadaRepository = jornadaRepository;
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
        ProgressoEtapa progressoEtapa = progressoEtapaRepository
                .findByJornadaIdAndEtapaId(jornadaId, etapaId)
                .orElseGet(() -> new ProgressoEtapa(jornadaId, etapaId));
        progressoEtapa.registrarEnvio();
        progressoEtapaRepository.save(progressoEtapa);
        return ProgressoEtapaDTO.de(progressoEtapa);
    }

    /**
     * Registra a avaliacao do professor sobre uma etapa. Mesma propagacao REQUIRED do
     * registrarEnvio, pelo mesmo motivo (atomicidade com quem chamou via Facade).
     * O credito de XP acontece AQUI, sincrono, na primeira aprovacao — nao existe
     * listener de evento pra isso: xpTotal e coluna de Jornada, que este metodo ja
     * tem em maos, sem fronteira de modulo a atravessar.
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
            if (primeiraAprovacao) {
                creditarXpNaJornada(jornadaId, xpConclusaoEtapa);
            }
        } else {
            progressoEtapa.solicitarRevisao();
        }

        progressoEtapaRepository.save(progressoEtapa);
        return new ResultadoAvaliacaoDTO(progressoEtapa.getEstado().name(), primeiraAprovacao);
    }

    private void creditarXpNaJornada(UUID jornadaId, int xp) {
        Jornada jornada = jornadaRepository.findById(jornadaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Jornada nao encontrada."));
        jornada.creditarXp(xp);
        jornadaRepository.save(jornada);
    }
}

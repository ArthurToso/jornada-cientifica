package br.ufpr.jornadacientifica.jornada.aplicacao;

import br.ufpr.jornadacientifica.jornada.dominio.Etapa;
import br.ufpr.jornadacientifica.jornada.dominio.Fase;
import br.ufpr.jornadacientifica.jornada.dominio.ProgressoEtapa;
import br.ufpr.jornadacientifica.jornada.dominio.SequenciaDeEtapas;
import br.ufpr.jornadacientifica.jornada.infra.EtapaRepository;
import br.ufpr.jornadacientifica.jornada.infra.FaseRepository;
import br.ufpr.jornadacientifica.jornada.infra.ProgressoEtapaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Responde se uma fase ja esta aberta para um aluno (RF12).
 *
 * Unico lugar onde essa pergunta e respondida. Os tres chamadores sao a trilha (mostra
 * quais fases estao liberadas), o detalhe da fase (recusa o conteudo de uma fase
 * fechada) e o envio de submissao (recusa producao numa fase que o aluno nem deveria
 * enxergar). Se cada um decidisse por conta, a tela mostraria um caminho que o servidor
 * recusa — o mesmo motivo que levou SequenciaDeEtapas a existir na fatia anterior.
 */
@Service
public class DesbloqueioDeFases {

    private static final int ORDEM_DA_PRIMEIRA_FASE = 1;

    private final FaseRepository faseRepository;
    private final EtapaRepository etapaRepository;
    private final ProgressoEtapaRepository progressoEtapaRepository;

    public DesbloqueioDeFases(
            FaseRepository faseRepository,
            EtapaRepository etapaRepository,
            ProgressoEtapaRepository progressoEtapaRepository) {
        this.faseRepository = faseRepository;
        this.etapaRepository = etapaRepository;
        this.progressoEtapaRepository = progressoEtapaRepository;
    }

    /**
     * A fase de ordem N abre quando todas as etapas obrigatorias da fase N-1 ja tiverem
     * sido aprovadas ao menos uma vez. A Fase 1 esta sempre aberta — nao ha anterior
     * para concluir, e sem isso ninguem comecaria a jornada.
     *
     * Repare que o criterio e "ja aprovadas", e nao "aprovadas agora": desbloqueio nao
     * se desfaz. Ver SequenciaDeEtapas.todasAsObrigatoriasJaAprovadas.
     *
     * Uma fase anterior sem nenhuma etapa obrigatoria cadastrada nunca abre a seguinte.
     * Liberar seria dar de graca o que ninguem tem como concluir. Hoje a unica fase sem
     * etapa e a 5, que e a ultima, entao a guarda nao segura nenhuma fase; ela continua
     * valendo para qualquer fase cadastrada sem etapa no futuro.
     *
     * Custo: uma consulta as etapas da fase anterior por fase perguntada. Montar a
     * trilha das 5 fases faz 5 dessas. E proposital — um metodo so, chamado pelos tres
     * lugares, em vez de uma versao esperta em cada um. Se algum dia pesar, o conserto e
     * carregar as etapas de todas as fases numa consulta, sem tocar na regra.
     */
    @Transactional(readOnly = true)
    public boolean estaDesbloqueada(UUID jornadaId, Fase fase) {
        if (fase.getOrdem() == ORDEM_DA_PRIMEIRA_FASE) {
            return true;
        }

        Optional<Fase> faseAnterior = faseRepository.findByOrdem(fase.getOrdem() - 1);
        if (faseAnterior.isEmpty()) {
            return false;
        }

        List<Etapa> etapasDaAnterior = etapaRepository.findByFaseIdOrderByOrdem(faseAnterior.get().getId());
        List<ProgressoEtapa> progressosDaJornada = progressoEtapaRepository.findByJornadaId(jornadaId);
        return SequenciaDeEtapas.de(etapasDaAnterior, progressosDaJornada).todasAsObrigatoriasJaAprovadas();
    }

    /** Mesma pergunta, quando quem chama tem o id da fase e nao a entidade. */
    @Transactional(readOnly = true)
    public boolean estaDesbloqueada(UUID jornadaId, UUID faseId) {
        Optional<Fase> fase = faseRepository.findById(faseId);
        if (fase.isEmpty()) {
            return false;
        }
        return estaDesbloqueada(jornadaId, fase.get());
    }

}

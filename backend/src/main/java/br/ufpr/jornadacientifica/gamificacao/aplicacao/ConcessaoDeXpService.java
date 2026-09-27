package br.ufpr.jornadacientifica.gamificacao.aplicacao;

import br.ufpr.jornadacientifica.gamificacao.api.evento.SubidaDeNivelEvent;
import br.ufpr.jornadacientifica.gamificacao.dominio.CreditoXp;
import br.ufpr.jornadacientifica.gamificacao.dominio.Nivel;
import br.ufpr.jornadacientifica.gamificacao.dominio.OrigemDoXp;
import br.ufpr.jornadacientifica.gamificacao.dominio.Pontuacao;
import br.ufpr.jornadacientifica.gamificacao.dominio.SubidaDeNivel;
import br.ufpr.jornadacientifica.gamificacao.dominio.TabelaDeNiveis;
import br.ufpr.jornadacientifica.gamificacao.infra.CreditoXpRepository;
import br.ufpr.jornadacientifica.gamificacao.infra.NivelRepository;
import br.ufpr.jornadacientifica.gamificacao.infra.PontuacaoRepository;
import br.ufpr.jornadacientifica.jornada.JornadaFacade;
import br.ufpr.jornadacientifica.jornada.api.JornadaDTO;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Concede XP a uma jornada e reposiciona o nivel.
 *
 * ESTE E O SERVICO QUE SUSTENTA A REGRA CRITICA: reaprovar uma etapa ja aprovada nao
 * concede XP de novo. A verificacao e a primeira coisa que o metodo faz, contra o
 * livro-razao (gam_credito_xp) — nao contra o estado da etapa, que mora em outro
 * modulo e que este aqui nao pode consultar.
 */
@Service
public class ConcessaoDeXpService {

    private final CreditoXpRepository creditoXpRepository;
    private final PontuacaoRepository pontuacaoRepository;
    private final NivelRepository nivelRepository;
    private final JornadaFacade jornadaFacade;
    private final ApplicationEventPublisher eventPublisher;

    public ConcessaoDeXpService(
            CreditoXpRepository creditoXpRepository,
            PontuacaoRepository pontuacaoRepository,
            NivelRepository nivelRepository,
            JornadaFacade jornadaFacade,
            ApplicationEventPublisher eventPublisher) {
        this.creditoXpRepository = creditoXpRepository;
        this.pontuacaoRepository = pontuacaoRepository;
        this.nivelRepository = nivelRepository;
        this.jornadaFacade = jornadaFacade;
        this.eventPublisher = eventPublisher;
    }

    /**
     * Credita XP uma unica vez por origem. RF14, RF33.
     *
     * Chamar duas vezes com a mesma origem (mesma etapa, mesma fase) e inofensivo e
     * NAO e erro: e o caminho normal quando o aluno reenvia uma etapa ja aprovada e o
     * professor aprova de novo. A segunda chamada simplesmente nao faz nada.
     *
     * @return true se o XP foi creditado agora; false se ja tinha sido creditado antes.
     */
    @Transactional
    public boolean creditar(UUID jornadaId, OrigemDoXp origem, UUID origemId, int xp) {
        if (creditoXpRepository.existsByJornadaIdAndOrigemAndOrigemId(jornadaId, origem, origemId)) {
            return false;
        }

        TabelaDeNiveis tabelaDeNiveis = carregarTabelaDeNiveis();
        Pontuacao pontuacao = carregarOuCriarPontuacao(jornadaId, tabelaDeNiveis);

        creditoXpRepository.save(new CreditoXp(jornadaId, origem, origemId, xp));

        SubidaDeNivel subida = pontuacao.creditar(xp, tabelaDeNiveis);
        pontuacaoRepository.save(pontuacao);

        if (subida.houveSubida()) {
            notificarSubida(jornadaId, tabelaDeNiveis, subida);
        }
        return true;
    }

    private TabelaDeNiveis carregarTabelaDeNiveis() {
        List<Nivel> niveis = nivelRepository.findAllByOrderByNumero();
        return new TabelaDeNiveis(niveis);
    }

    /**
     * A linha de pontuacao nasce preguicosamente, no primeiro credito — do mesmo jeito
     * que ProgressoEtapa nasce no primeiro envio. Um aluno que ainda nao teve nenhuma
     * etapa aprovada nao tem linha aqui, e a tela de conquistas trata essa ausencia
     * como "zero XP, nivel 1".
     */
    private Pontuacao carregarOuCriarPontuacao(UUID jornadaId, TabelaDeNiveis tabelaDeNiveis) {
        return pontuacaoRepository
                .findByJornadaId(jornadaId)
                .orElseGet(() -> new Pontuacao(jornadaId, tabelaDeNiveis));
    }

    /**
     * Um SubidaDeNivelEvent por nivel atravessado (RF36) — um credito grande pode pular
     * mais de um degrau de uma vez. Quem grava o aviso e o modulo notificacao (JC0086,
     * ADR-010); a protecao contra aviso repetido do mesmo nivel mora la, na UNIQUE da
     * central, com o nivelId como origem.
     *
     * QUANDO O AVISO SAI: este metodo roda dentro do ouvinte de XP, que ja e um
     * "depois do commit" da aprovacao, numa transacao nova (REQUIRES_NEW). O evento
     * publicado aqui espera o commit DESSA transacao nova. Se o credito de XP der
     * rollback, o aluno nao e avisado de um nivel que nao ganhou.
     */
    private void notificarSubida(UUID jornadaId, TabelaDeNiveis tabelaDeNiveis, SubidaDeNivel subida) {
        // A central avisa usuarios, e este modulo so conhece a jornada. Jornada que nao
        // existe nao acontece na pratica (o credito veio de um evento dela); se
        // acontecer, o XP fica e so o aviso nao sai.
        Optional<JornadaDTO> jornada = jornadaFacade.obterJornadaPorId(jornadaId);
        if (jornada.isEmpty()) {
            return;
        }
        UUID alunoId = jornada.get().alunoId();

        List<Nivel> alcancados = tabelaDeNiveis.niveisAlcancadosEntre(subida.de(), subida.para());
        for (Nivel nivel : alcancados) {
            eventPublisher.publishEvent(
                    new SubidaDeNivelEvent(alunoId, nivel.getId(), nivel.getNumero(), nivel.getNome()));
        }
    }
}

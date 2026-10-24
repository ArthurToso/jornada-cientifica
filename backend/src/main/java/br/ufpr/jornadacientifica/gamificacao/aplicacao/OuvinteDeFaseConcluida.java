package br.ufpr.jornadacientifica.gamificacao.aplicacao;

import br.ufpr.jornadacientifica.gamificacao.dominio.OrigemDoXp;
import br.ufpr.jornadacientifica.jornada.api.evento.FaseConcluidaEvent;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Converte a conclusao de uma fase em XP, emblema e beneficios. RF14, RF33, RF34, RF77.
 *
 * Mesma mecanica de @TransactionalEventListener + REQUIRES_NEW explicada em
 * {@link OuvinteDeSubmissaoAprovada}.
 *
 * O FaseConcluidaEvent PODE CHEGAR MAIS DE UMA VEZ para a mesma fase: quando o aluno
 * reabre uma etapa ja aprovada e o professor aprova de novo, a fase fecha outra vez e
 * o evento sai outra vez. Este metodo nao tenta se defender disso — quem se defende
 * sao os servicos abaixo, cada um consultando o que ja concedeu. E de proposito:
 * a memoria do que ja foi dado tem que estar do lado de quem da.
 *
 * Os beneficios (JC0081) so saem na PRIMEIRA conclusao da fase, e quem diz que e a
 * primeira e o livro-razao de XP: creditar() devolve true so quando o credito da fase
 * entrou agora. Os tres servicos participam da mesma transacao (REQUIRES_NEW deste
 * metodo), entao ou XP e beneficios saem juntos, ou nenhum sai.
 */
@Component
public class OuvinteDeFaseConcluida {

    private final ConcessaoDeXpService concessaoDeXpService;
    private final ConcessaoDeEmblemaService concessaoDeEmblemaService;
    private final ConcessaoDeBeneficioService concessaoDeBeneficioService;

    public OuvinteDeFaseConcluida(
            ConcessaoDeXpService concessaoDeXpService,
            ConcessaoDeEmblemaService concessaoDeEmblemaService,
            ConcessaoDeBeneficioService concessaoDeBeneficioService) {
        this.concessaoDeXpService = concessaoDeXpService;
        this.concessaoDeEmblemaService = concessaoDeEmblemaService;
        this.concessaoDeBeneficioService = concessaoDeBeneficioService;
    }

    @TransactionalEventListener
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void aoConcluirFase(FaseConcluidaEvent evento) {
        boolean primeiraConclusao = concessaoDeXpService.creditar(
                evento.jornadaId(), OrigemDoXp.FASE, evento.faseId(), evento.xpConclusaoFase());
        concessaoDeEmblemaService.concederPelaFase(evento.jornadaId(), evento.faseOrdem());

        // Nao retroativo: numa reaprovacao, o credito da fase ja existe e o beneficio
        // cadastrado depois da primeira conclusao nao e concedido.
        if (primeiraConclusao) {
            concessaoDeBeneficioService.concederPelaFase(evento.jornadaId(), evento.faseId(), evento.faseNome());
        }
    }
}

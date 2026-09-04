package br.ufpr.jornadacientifica.gamificacao.aplicacao;

import br.ufpr.jornadacientifica.gamificacao.dominio.OrigemDoXp;
import br.ufpr.jornadacientifica.jornada.api.evento.FaseConcluidaEvent;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Converte a conclusao de uma fase em XP e em emblema. RF33, RF34.
 *
 * Mesma mecanica de @TransactionalEventListener + REQUIRES_NEW explicada em
 * {@link OuvinteDeSubmissaoAprovada}.
 *
 * O FaseConcluidaEvent PODE CHEGAR MAIS DE UMA VEZ para a mesma fase: quando o aluno
 * reabre uma etapa ja aprovada e o professor aprova de novo, a fase fecha outra vez e
 * o evento sai outra vez. Este metodo nao tenta se defender disso — quem se defende
 * sao os dois servicos abaixo, cada um consultando o que ja concedeu. E de proposito:
 * a memoria do que ja foi dado tem que estar do lado de quem da.
 */
@Component
public class OuvinteDeFaseConcluida {

    private final ConcessaoDeXpService concessaoDeXpService;
    private final ConcessaoDeEmblemaService concessaoDeEmblemaService;

    public OuvinteDeFaseConcluida(
            ConcessaoDeXpService concessaoDeXpService, ConcessaoDeEmblemaService concessaoDeEmblemaService) {
        this.concessaoDeXpService = concessaoDeXpService;
        this.concessaoDeEmblemaService = concessaoDeEmblemaService;
    }

    @TransactionalEventListener
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void aoConcluirFase(FaseConcluidaEvent evento) {
        concessaoDeXpService.creditar(
                evento.jornadaId(), OrigemDoXp.FASE, evento.faseId(), evento.xpConclusaoFase());
        concessaoDeEmblemaService.concederPelaFase(evento.jornadaId(), evento.faseOrdem());
    }
}

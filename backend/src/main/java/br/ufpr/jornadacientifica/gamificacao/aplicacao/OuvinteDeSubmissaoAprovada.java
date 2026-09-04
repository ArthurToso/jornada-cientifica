package br.ufpr.jornadacientifica.gamificacao.aplicacao;

import br.ufpr.jornadacientifica.gamificacao.dominio.OrigemDoXp;
import br.ufpr.jornadacientifica.submissao.api.evento.SubmissaoAprovadaEvent;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Converte a aprovacao de uma etapa em XP. RF14.
 *
 * Esta classe e a UNICA porta de entrada de {@code submissao} para {@code gamificacao},
 * e a seta aponta so num sentido: aqui importamos {@code submissao.api.evento} (um
 * contrato publico, como um DTO), e {@code submissao} nao importa nada daqui. Nao
 * existe GamificacaoFacade — nenhum modulo chama este, entao uma Facade seria uma
 * abstracao sem chamador.
 *
 * DUAS COISAS DE FRAMEWORK QUE NAO APARECEM NO ARQUIVO:
 *
 * 1. @TransactionalEventListener, sem parametros, roda na fase AFTER_COMMIT: o metodo
 *    so e chamado DEPOIS que a transacao do professor (a que gravou o Feedback e mudou
 *    o estado da etapa) commitou. Se aquela transacao der rollback, este metodo nunca
 *    roda e nenhum XP e concedido.
 *
 * 2. Rodando depois do commit, nao ha mais transacao aberta — sem
 *    Propagation.REQUIRES_NEW nada do que este metodo escrevesse seria persistido, e
 *    sem erro nenhum. E a armadilha classica desse par de anotacoes.
 *
 * O preco de REQUIRES_NEW: se a concessao de XP falhar, a aprovacao ja esta commitada
 * e nao volta atras. E o certo para este dominio — o parecer do professor e o fato
 * que importa; o XP e consequencia. Um XP perdido se conserta reprocessando; um
 * parecer perdido, nao.
 */
@Component
public class OuvinteDeSubmissaoAprovada {

    private final ConcessaoDeXpService concessaoDeXpService;

    public OuvinteDeSubmissaoAprovada(ConcessaoDeXpService concessaoDeXpService) {
        this.concessaoDeXpService = concessaoDeXpService;
    }

    /**
     * Credita o XP de conclusao da etapa. O valor vem no evento porque e configuravel
     * em banco (jrn_etapa.xp_conclusao, RNF14) e este modulo nao le tabela de outro.
     */
    @TransactionalEventListener
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void aoAprovarSubmissao(SubmissaoAprovadaEvent evento) {
        concessaoDeXpService.creditar(
                evento.jornadaId(), OrigemDoXp.ETAPA, evento.etapaId(), evento.xpConclusaoEtapa());
    }
}

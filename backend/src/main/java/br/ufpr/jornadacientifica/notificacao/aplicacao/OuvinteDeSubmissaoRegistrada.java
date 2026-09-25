package br.ufpr.jornadacientifica.notificacao.aplicacao;

import br.ufpr.jornadacientifica.notificacao.dominio.TipoNotificacao;
import br.ufpr.jornadacientifica.submissao.api.evento.SubmissaoRegistradaEvent;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Avisa o professor de que um aluno dele enviou uma entrega (RF80).
 *
 * Mesma mecanica do OuvinteDeSubmissaoAvaliada (e do ADR-005 secao 4): roda depois do
 * commit do envio do aluno, numa transacao nova. Se gravar o aviso falhar, a entrega ja
 * esta registrada e nao volta atras.
 *
 * O professor e o nome do aluno ja chegam no evento, resolvidos pelo submissao: este
 * modulo continua sem importar nenhuma Facade (ADR-010).
 */
@Component
public class OuvinteDeSubmissaoRegistrada {

    private final NotificacaoService notificacaoService;

    public OuvinteDeSubmissaoRegistrada(NotificacaoService notificacaoService) {
        this.notificacaoService = notificacaoService;
    }

    /**
     * A origem e a submissao: cada versao e uma submissao nova, entao cada versao gera o
     * seu aviso, e o mesmo evento repetido nao duplica.
     */
    @TransactionalEventListener
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void aoRegistrarSubmissao(SubmissaoRegistradaEvent evento) {
        // Aluno sem turma ativa: nao ha professor a avisar (ADR-006 secao 5).
        if (evento.professorId() == null) {
            return;
        }

        notificacaoService.registrar(
                evento.professorId(),
                TipoNotificacao.ENTREGA_RECEBIDA,
                "Nova entrega: " + evento.etapaNome(),
                evento.alunoNome() + " enviou a versão " + evento.numeroVersao() + " de " + evento.etapaNome() + ".",
                "/professor/avaliacoes/" + evento.submissaoId(),
                evento.submissaoId());
    }
}

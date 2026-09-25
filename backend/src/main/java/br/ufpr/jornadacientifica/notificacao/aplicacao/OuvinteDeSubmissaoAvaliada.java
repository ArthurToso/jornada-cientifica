package br.ufpr.jornadacientifica.notificacao.aplicacao;

import br.ufpr.jornadacientifica.notificacao.dominio.TipoNotificacao;
import br.ufpr.jornadacientifica.submissao.api.evento.SubmissaoAvaliadaEvent;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Avisa o aluno de que o professor avaliou a entrega dele (RF29, RNF03).
 *
 * A seta aponta num sentido so: aqui importamos submissao.api.evento (contrato publico,
 * como um DTO), e submissao nao sabe que notificacao existe (ADR-010).
 *
 * Mesma mecanica do OuvinteDeSubmissaoAprovada da gamificacao (ADR-005 secao 4), que nao
 * aparece no arquivo:
 * 1. @TransactionalEventListener, sem parametros, roda DEPOIS do commit da transacao do
 *    professor. Se a avaliacao der rollback, este metodo nunca roda.
 * 2. Depois do commit nao ha transacao aberta; sem REQUIRES_NEW, a notificacao gravada
 *    aqui simplesmente nao persistiria, e sem erro nenhum.
 * Se gravar o aviso falhar, a avaliacao ja esta commitada e nao volta atras: o parecer e
 * o fato que importa, o aviso e consequencia.
 */
@Component
public class OuvinteDeSubmissaoAvaliada {

    private final NotificacaoService notificacaoService;

    public OuvinteDeSubmissaoAvaliada(NotificacaoService notificacaoService) {
        this.notificacaoService = notificacaoService;
    }

    /**
     * O texto e o link sao montados aqui, uma vez, e gravados prontos: abrir o sino nao
     * consulta outro modulo (ADR-010 secao 3). A origem e a submissao avaliada — cada
     * submissao recebe no maximo um feedback, entao um aviso por avaliacao.
     */
    @TransactionalEventListener
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void aoAvaliarSubmissao(SubmissaoAvaliadaEvent evento) {
        String link = "/aluno/fases/" + evento.faseId() + "/etapas/" + evento.etapaId() + "/resultado";

        if ("APROVADO".equals(evento.decisao())) {
            notificacaoService.registrar(
                    evento.alunoId(),
                    TipoNotificacao.AVALIACAO_APROVADA,
                    "Entrega aprovada: " + evento.etapaNome(),
                    "O professor aprovou sua entrega. Veja o parecer.",
                    link,
                    evento.submissaoId());
            return;
        }

        // Revisao: o texto diz o que o aluno precisa fazer (RNF03).
        notificacaoService.registrar(
                evento.alunoId(),
                TipoNotificacao.AVALIACAO_REVISAO,
                "Revisão pedida: " + evento.etapaNome(),
                "O professor pediu ajustes. Leia o parecer e envie uma nova versão.",
                link,
                evento.submissaoId());
    }
}

package br.ufpr.jornadacientifica.notificacao.aplicacao;

import br.ufpr.jornadacientifica.gamificacao.api.evento.BeneficioConcedidoEvent;
import br.ufpr.jornadacientifica.notificacao.dominio.TipoNotificacao;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Avisa o aluno de que ganhou um beneficio (RF82).
 *
 * Mesma mecanica do OuvinteDeSubidaDeNivel: o evento e publicado pela gamificacao DENTRO
 * do ouvinte de fase concluida, que ja roda depois do commit da aprovacao, numa transacao
 * nova. Este metodo espera o commit dessa segunda transacao — a que grava XP e
 * beneficios juntos. Se ela der rollback, o aluno nao e avisado de um beneficio que nao
 * ganhou.
 */
@Component
public class OuvinteDeBeneficioConcedido {

    private final NotificacaoService notificacaoService;

    public OuvinteDeBeneficioConcedido(NotificacaoService notificacaoService) {
        this.notificacaoService = notificacaoService;
    }

    /** A origem e a concessao: um aviso por beneficio ganho, sem duplicata. */
    @TransactionalEventListener
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void aoConcederBeneficio(BeneficioConcedidoEvent evento) {
        notificacaoService.registrar(
                evento.alunoId(),
                TipoNotificacao.BENEFICIO_CONCEDIDO,
                "Benefício conquistado: " + evento.beneficioTitulo(),
                "Você ganhou este benefício ao concluir a fase " + evento.faseNome()
                        + ". Veja como usar em Conquistas.",
                "/aluno/conquistas",
                evento.concessaoId());
    }
}

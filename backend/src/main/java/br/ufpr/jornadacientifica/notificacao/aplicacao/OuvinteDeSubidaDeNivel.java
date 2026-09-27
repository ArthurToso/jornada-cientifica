package br.ufpr.jornadacientifica.notificacao.aplicacao;

import br.ufpr.jornadacientifica.gamificacao.api.evento.SubidaDeNivelEvent;
import br.ufpr.jornadacientifica.notificacao.dominio.TipoNotificacao;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Poe no sino o aviso de que o aluno alcancou um nivel novo (RF36). Ate a JC0086 esse
 * aviso morava na gamificacao e so aparecia em Conquistas.
 *
 * Mesma mecanica dos outros ouvintes (ADR-010 secao 7), com um degrau a mais que nao
 * aparece no arquivo: o evento e publicado pela gamificacao DENTRO do ouvinte de XP,
 * que ja roda depois do commit da aprovacao, numa transacao nova. Este metodo espera o
 * commit dessa segunda transacao. A ordem fica: aprovacao commitada -> XP creditado e
 * commitado -> aviso gravado.
 */
@Component
public class OuvinteDeSubidaDeNivel {

    private final NotificacaoService notificacaoService;

    public OuvinteDeSubidaDeNivel(NotificacaoService notificacaoService) {
        this.notificacaoService = notificacaoService;
    }

    /** A origem e o nivel: cada aluno recebe no maximo um aviso por nivel. */
    @TransactionalEventListener
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void aoSubirDeNivel(SubidaDeNivelEvent evento) {
        notificacaoService.registrar(
                evento.alunoId(),
                TipoNotificacao.NIVEL_ALCANCADO,
                "Novo nível: " + evento.nivelNome(),
                "Você alcançou o nível " + evento.nivelNumero() + ", " + evento.nivelNome()
                        + ". Veja suas conquistas.",
                "/aluno/conquistas",
                evento.nivelId());
    }
}

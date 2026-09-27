package br.ufpr.jornadacientifica.notificacao.aplicacao;

import br.ufpr.jornadacientifica.notificacao.dominio.TipoNotificacao;
import br.ufpr.jornadacientifica.turma.api.evento.MatriculaRealizadaEvent;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Avisa o aluno de que foi matriculado numa turma e a jornada esta liberada (RF81).
 *
 * Mesma mecanica dos outros ouvintes (ADR-005 secao 4, ADR-010 secao 7): roda depois do
 * commit da matricula, numa transacao nova. Se a matricula der rollback — um 409 da
 * corrida entre dois professores, por exemplo —, este metodo nunca roda, e o aluno nao
 * recebe aviso de uma matricula que nao existe.
 */
@Component
public class OuvinteDeMatriculaRealizada {

    private final NotificacaoService notificacaoService;

    public OuvinteDeMatriculaRealizada(NotificacaoService notificacaoService) {
        this.notificacaoService = notificacaoService;
    }

    /**
     * A origem e o eventoId, e nao o id da matricula: a rematricula reaproveita a linha,
     * e precisa gerar aviso novo (ver MatriculaRealizadaEvent).
     */
    @TransactionalEventListener
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void aoRealizarMatricula(MatriculaRealizadaEvent evento) {
        notificacaoService.registrar(
                evento.alunoId(),
                TipoNotificacao.MATRICULA_REALIZADA,
                "Matrícula na turma " + evento.turmaCodigo(),
                "Sua matrícula na turma " + evento.turmaCodigo() + " está ativa. Sua jornada já está liberada.",
                "/aluno/dashboard",
                evento.eventoId());
    }
}

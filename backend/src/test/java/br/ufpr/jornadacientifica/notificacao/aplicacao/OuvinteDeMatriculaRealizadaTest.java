package br.ufpr.jornadacientifica.notificacao.aplicacao;

import br.ufpr.jornadacientifica.notificacao.dominio.Notificacao;
import br.ufpr.jornadacientifica.notificacao.dominio.TipoNotificacao;
import br.ufpr.jornadacientifica.notificacao.infra.NotificacaoRepository;
import br.ufpr.jornadacientifica.turma.api.evento.MatriculaRealizadaEvent;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * O aviso de matricula ao aluno (RF81): o texto combinado, o link para o dashboard, um
 * aviso por matricula ou rematricula, e sem duplicata do mesmo evento.
 */
class OuvinteDeMatriculaRealizadaTest {

    private final NotificacaoRepository repository = mock(NotificacaoRepository.class);
    private final OuvinteDeMatriculaRealizada ouvinte =
            new OuvinteDeMatriculaRealizada(new NotificacaoService(repository));

    private final UUID alunoId = UUID.randomUUID();
    private final UUID matriculaId = UUID.randomUUID();

    @Test
    void avisaOAlunoQueAJornadaEstaLiberada() {
        UUID eventoId = UUID.randomUUID();

        ouvinte.aoRealizarMatricula(evento(eventoId));

        ArgumentCaptor<Notificacao> captor = ArgumentCaptor.forClass(Notificacao.class);
        verify(repository).save(captor.capture());
        Notificacao aviso = captor.getValue();
        assertThat(aviso.getDestinatarioId()).isEqualTo(alunoId);
        assertThat(aviso.getTipo()).isEqualTo(TipoNotificacao.MATRICULA_REALIZADA);
        assertThat(aviso.getTitulo()).isEqualTo("Matrícula na turma TADS-MC-2026-1");
        assertThat(aviso.getTexto())
                .isEqualTo("Sua matrícula na turma TADS-MC-2026-1 está ativa. Sua jornada já está liberada.");
        assertThat(aviso.getLink()).isEqualTo("/aluno/dashboard");
        assertThat(aviso.getOrigemId()).isEqualTo(eventoId);
    }

    /** Matricular, sair e voltar para a mesma turma: a mesma matricula, dois avisos. */
    @Test
    void rematriculaGeraAvisoNovo() {
        ouvinte.aoRealizarMatricula(evento(UUID.randomUUID()));
        ouvinte.aoRealizarMatricula(evento(UUID.randomUUID()));

        verify(repository, times(2)).save(any(Notificacao.class));
    }

    @Test
    void oMesmoEventoDeNovoNaoDuplicaOAviso() {
        UUID eventoId = UUID.randomUUID();
        when(repository.existsByDestinatarioIdAndTipoAndOrigemId(alunoId, TipoNotificacao.MATRICULA_REALIZADA, eventoId))
                .thenReturn(false)
                .thenReturn(true);

        ouvinte.aoRealizarMatricula(evento(eventoId));
        ouvinte.aoRealizarMatricula(evento(eventoId));

        verify(repository, times(1)).save(any(Notificacao.class));
    }

    private MatriculaRealizadaEvent evento(UUID eventoId) {
        return new MatriculaRealizadaEvent(eventoId, matriculaId, alunoId, "TADS-MC-2026-1", "Metodologia Científica");
    }
}

package br.ufpr.jornadacientifica.notificacao.aplicacao;

import br.ufpr.jornadacientifica.notificacao.dominio.Notificacao;
import br.ufpr.jornadacientifica.notificacao.dominio.TipoNotificacao;
import br.ufpr.jornadacientifica.notificacao.infra.NotificacaoRepository;
import br.ufpr.jornadacientifica.submissao.api.evento.SubmissaoRegistradaEvent;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * O aviso de entrega ao professor (RF80): o texto no formato combinado, o link para a
 * tela de avaliacao, nada para aluno sem turma, um aviso por versao e sem duplicata.
 */
class OuvinteDeSubmissaoRegistradaTest {

    private final NotificacaoRepository repository = mock(NotificacaoRepository.class);
    private final OuvinteDeSubmissaoRegistrada ouvinte =
            new OuvinteDeSubmissaoRegistrada(new NotificacaoService(repository));

    private final UUID alunoId = UUID.randomUUID();
    private final UUID professorId = UUID.randomUUID();
    private final UUID etapaId = UUID.randomUUID();

    @Test
    void avisaOProfessorComONomeDoAlunoEAVersao() {
        UUID submissaoId = UUID.randomUUID();

        ouvinte.aoRegistrarSubmissao(evento(submissaoId, professorId, 2));

        ArgumentCaptor<Notificacao> captor = ArgumentCaptor.forClass(Notificacao.class);
        verify(repository).save(captor.capture());
        Notificacao aviso = captor.getValue();
        assertThat(aviso.getDestinatarioId()).isEqualTo(professorId);
        assertThat(aviso.getTipo()).isEqualTo(TipoNotificacao.ENTREGA_RECEBIDA);
        assertThat(aviso.getTitulo()).isEqualTo("Nova entrega: Introdução");
        assertThat(aviso.getTexto()).isEqualTo("Ana Souza enviou a versão 2 de Introdução.");
        assertThat(aviso.getLink()).isEqualTo("/professor/avaliacoes/" + submissaoId);
        assertThat(aviso.getOrigemId()).isEqualTo(submissaoId);
    }

    /** Sem turma ativa nao ha quem avaliar (ADR-006 secao 5): ninguem e avisado. */
    @Test
    void alunoSemTurmaNaoAvisaNinguem() {
        ouvinte.aoRegistrarSubmissao(evento(UUID.randomUUID(), null, 1));

        verify(repository, never()).save(any(Notificacao.class));
    }

    @Test
    void cadaVersaoGeraOSeuAviso() {
        ouvinte.aoRegistrarSubmissao(evento(UUID.randomUUID(), professorId, 1));
        ouvinte.aoRegistrarSubmissao(evento(UUID.randomUUID(), professorId, 2));

        verify(repository, times(2)).save(any(Notificacao.class));
    }

    @Test
    void oMesmoEventoDeNovoNaoDuplicaOAviso() {
        UUID submissaoId = UUID.randomUUID();
        when(repository.existsByDestinatarioIdAndTipoAndOrigemId(professorId, TipoNotificacao.ENTREGA_RECEBIDA, submissaoId))
                .thenReturn(false)
                .thenReturn(true);

        ouvinte.aoRegistrarSubmissao(evento(submissaoId, professorId, 1));
        ouvinte.aoRegistrarSubmissao(evento(submissaoId, professorId, 1));

        verify(repository, times(1)).save(any(Notificacao.class));
    }

    private SubmissaoRegistradaEvent evento(UUID submissaoId, UUID professor, int versao) {
        return new SubmissaoRegistradaEvent(
                submissaoId, alunoId, "Ana Souza", professor, etapaId, "Introdução", versao, Instant.now());
    }
}

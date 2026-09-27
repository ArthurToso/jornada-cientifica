package br.ufpr.jornadacientifica.notificacao.aplicacao;

import br.ufpr.jornadacientifica.gamificacao.api.evento.SubidaDeNivelEvent;
import br.ufpr.jornadacientifica.notificacao.dominio.Notificacao;
import br.ufpr.jornadacientifica.notificacao.dominio.TipoNotificacao;
import br.ufpr.jornadacientifica.notificacao.infra.NotificacaoRepository;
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
 * O aviso de subida de nivel no sino (RF36): texto, link para Conquistas, um aviso por
 * nivel e sem duplicata do mesmo nivel.
 */
class OuvinteDeSubidaDeNivelTest {

    private final NotificacaoRepository repository = mock(NotificacaoRepository.class);
    private final OuvinteDeSubidaDeNivel ouvinte = new OuvinteDeSubidaDeNivel(new NotificacaoService(repository));

    private final UUID alunoId = UUID.randomUUID();

    @Test
    void avisaOAlunoDoNivelNovo() {
        UUID nivelId = UUID.randomUUID();

        ouvinte.aoSubirDeNivel(new SubidaDeNivelEvent(alunoId, nivelId, 2, "Aprendiz"));

        ArgumentCaptor<Notificacao> captor = ArgumentCaptor.forClass(Notificacao.class);
        verify(repository).save(captor.capture());
        Notificacao aviso = captor.getValue();
        assertThat(aviso.getDestinatarioId()).isEqualTo(alunoId);
        assertThat(aviso.getTipo()).isEqualTo(TipoNotificacao.NIVEL_ALCANCADO);
        assertThat(aviso.getTitulo()).isEqualTo("Novo nível: Aprendiz");
        assertThat(aviso.getTexto()).isEqualTo("Você alcançou o nível 2, Aprendiz. Veja suas conquistas.");
        assertThat(aviso.getLink()).isEqualTo("/aluno/conquistas");
        assertThat(aviso.getOrigemId()).isEqualTo(nivelId);
    }

    /** Duas subidas seguidas (ou um credito que pula dois degraus): dois avisos. */
    @Test
    void duasSubidasGeramDoisAvisos() {
        ouvinte.aoSubirDeNivel(new SubidaDeNivelEvent(alunoId, UUID.randomUUID(), 2, "Aprendiz"));
        ouvinte.aoSubirDeNivel(new SubidaDeNivelEvent(alunoId, UUID.randomUUID(), 3, "Pesquisador"));

        verify(repository, times(2)).save(any(Notificacao.class));
    }

    @Test
    void oMesmoNivelDeNovoNaoDuplicaOAviso() {
        UUID nivelId = UUID.randomUUID();
        when(repository.existsByDestinatarioIdAndTipoAndOrigemId(alunoId, TipoNotificacao.NIVEL_ALCANCADO, nivelId))
                .thenReturn(false)
                .thenReturn(true);

        ouvinte.aoSubirDeNivel(new SubidaDeNivelEvent(alunoId, nivelId, 2, "Aprendiz"));
        ouvinte.aoSubirDeNivel(new SubidaDeNivelEvent(alunoId, nivelId, 2, "Aprendiz"));

        verify(repository, times(1)).save(any(Notificacao.class));
    }
}

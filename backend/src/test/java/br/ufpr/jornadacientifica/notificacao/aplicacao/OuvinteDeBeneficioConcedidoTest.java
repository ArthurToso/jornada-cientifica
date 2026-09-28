package br.ufpr.jornadacientifica.notificacao.aplicacao;

import br.ufpr.jornadacientifica.gamificacao.api.evento.BeneficioConcedidoEvent;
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

/** O aviso de beneficio ganho (RF82): texto, link para Conquistas e sem duplicata. */
class OuvinteDeBeneficioConcedidoTest {

    private final NotificacaoRepository repository = mock(NotificacaoRepository.class);
    private final OuvinteDeBeneficioConcedido ouvinte =
            new OuvinteDeBeneficioConcedido(new NotificacaoService(repository));

    private final UUID alunoId = UUID.randomUUID();

    @Test
    void avisaOAlunoComOTituloEAFase() {
        UUID concessaoId = UUID.randomUUID();

        ouvinte.aoConcederBeneficio(new BeneficioConcedidoEvent(concessaoId, alunoId, "Ponto extra", "Aprendiz de Título"));

        ArgumentCaptor<Notificacao> captor = ArgumentCaptor.forClass(Notificacao.class);
        verify(repository).save(captor.capture());
        Notificacao aviso = captor.getValue();
        assertThat(aviso.getDestinatarioId()).isEqualTo(alunoId);
        assertThat(aviso.getTipo()).isEqualTo(TipoNotificacao.BENEFICIO_CONCEDIDO);
        assertThat(aviso.getTitulo()).isEqualTo("Benefício conquistado: Ponto extra");
        assertThat(aviso.getTexto())
                .isEqualTo("Você ganhou este benefício ao concluir a fase Aprendiz de Título. Veja como usar em Conquistas.");
        assertThat(aviso.getLink()).isEqualTo("/aluno/conquistas");
        assertThat(aviso.getOrigemId()).isEqualTo(concessaoId);
    }

    @Test
    void oMesmoEventoDeNovoNaoDuplicaOAviso() {
        UUID concessaoId = UUID.randomUUID();
        when(repository.existsByDestinatarioIdAndTipoAndOrigemId(alunoId, TipoNotificacao.BENEFICIO_CONCEDIDO, concessaoId))
                .thenReturn(false)
                .thenReturn(true);
        BeneficioConcedidoEvent evento = new BeneficioConcedidoEvent(concessaoId, alunoId, "Ponto extra", "Fase 1");

        ouvinte.aoConcederBeneficio(evento);
        ouvinte.aoConcederBeneficio(evento);

        verify(repository, times(1)).save(any(Notificacao.class));
    }
}

package br.ufpr.jornadacientifica.notificacao.aplicacao;

import br.ufpr.jornadacientifica.comum.excecao.RecursoNaoEncontradoException;
import br.ufpr.jornadacientifica.notificacao.api.PaginaDeNotificacoesDTO;
import br.ufpr.jornadacientifica.notificacao.dominio.Notificacao;
import br.ufpr.jornadacientifica.notificacao.dominio.TipoNotificacao;
import br.ufpr.jornadacientifica.notificacao.infra.NotificacaoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Casos de uso da central: idempotencia do registro, isolamento entre usuarios (regra 6)
 * e as duas formas de marcar como lida.
 */
class NotificacaoServiceTest {

    private final NotificacaoRepository repository = mock(NotificacaoRepository.class);
    private final NotificacaoService service = new NotificacaoService(repository);

    private final UUID alunoId = UUID.randomUUID();
    private final UUID outroUsuarioId = UUID.randomUUID();
    private final UUID submissaoId = UUID.randomUUID();

    @Test
    void registraUmAvisoNovo() {
        when(repository.existsByDestinatarioIdAndTipoAndOrigemId(alunoId, TipoNotificacao.AVALIACAO_APROVADA, submissaoId))
                .thenReturn(false);

        boolean gravou = registrarAprovacao();

        assertThat(gravou).isTrue();
        verify(repository).save(any(Notificacao.class));
    }

    /** Um evento reprocessado (mesmo destinatario, tipo e origem) nao duplica o aviso. */
    @Test
    void naoDuplicaQuandoOMesmoEventoChegaDeNovo() {
        when(repository.existsByDestinatarioIdAndTipoAndOrigemId(alunoId, TipoNotificacao.AVALIACAO_APROVADA, submissaoId))
                .thenReturn(true);

        boolean gravou = registrarAprovacao();

        assertThat(gravou).isFalse();
        verify(repository, never()).save(any(Notificacao.class));
    }

    @Test
    void listaSoAsDoUsuarioLogado() {
        Notificacao minha = aviso(alunoId);
        when(repository.findByDestinatarioIdOrderByCriadaEmDesc(alunoId, PageRequest.of(0, 10)))
                .thenReturn(new PageImpl<>(List.of(minha), PageRequest.of(0, 10), 1));

        PaginaDeNotificacoesDTO pagina = service.listar(alunoId, 0, 10);

        assertThat(pagina.itens()).extracting(item -> item.id()).containsExactly(minha.getId());
        assertThat(pagina.total()).isEqualTo(1);
    }

    @Test
    void recusaPaginacaoForaDosLimites() {
        assertThatThrownBy(() -> service.listar(alunoId, -1, 10)).isInstanceOf(PaginacaoInvalidaException.class);
        assertThatThrownBy(() -> service.listar(alunoId, 0, 0)).isInstanceOf(PaginacaoInvalidaException.class);
        assertThatThrownBy(() -> service.listar(alunoId, 0, 51)).isInstanceOf(PaginacaoInvalidaException.class);
        verify(repository, never()).findByDestinatarioIdOrderByCriadaEmDesc(any(UUID.class), any(Pageable.class));
    }

    @Test
    void marcaComoLidaAPropriaNotificacao() {
        Notificacao minha = aviso(alunoId);
        when(repository.findById(minha.getId())).thenReturn(Optional.of(minha));

        service.marcarComoLida(alunoId, minha.getId());

        assertThat(minha.isLida()).isTrue();
        verify(repository).save(minha);
    }

    /** Regra 6: a notificacao de outro usuario responde como inexistente e nao muda. */
    @Test
    void naoMarcaNotificacaoDeOutroUsuario() {
        Notificacao deOutro = aviso(outroUsuarioId);
        when(repository.findById(deOutro.getId())).thenReturn(Optional.of(deOutro));

        assertThatThrownBy(() -> service.marcarComoLida(alunoId, deOutro.getId()))
                .isInstanceOf(RecursoNaoEncontradoException.class);

        assertThat(deOutro.isLida()).isFalse();
        verify(repository, never()).save(any(Notificacao.class));
    }

    @Test
    void marcaTodasAsNaoLidasDoUsuario() {
        Notificacao primeira = aviso(alunoId);
        Notificacao segunda = aviso(alunoId);
        when(repository.findByDestinatarioIdAndLidaEmIsNull(alunoId)).thenReturn(List.of(primeira, segunda));

        service.marcarTodasComoLidas(alunoId);

        assertThat(primeira.isLida()).isTrue();
        assertThat(segunda.isLida()).isTrue();
        verify(repository).saveAll(List.of(primeira, segunda));
    }

    @Test
    void contaAsNaoLidasDoUsuario() {
        when(repository.countByDestinatarioIdAndLidaEmIsNull(alunoId)).thenReturn(3L);

        assertThat(service.contarNaoLidas(alunoId).naoLidas()).isEqualTo(3L);
    }

    private boolean registrarAprovacao() {
        return service.registrar(
                alunoId, TipoNotificacao.AVALIACAO_APROVADA, "Entrega aprovada: Título",
                "O professor aprovou sua entrega. Veja o parecer.", "/aluno/fases/f/etapas/e/resultado", submissaoId);
    }

    private Notificacao aviso(UUID destinatarioId) {
        return new Notificacao(
                destinatarioId, TipoNotificacao.AVALIACAO_REVISAO, "Revisão pedida: Introdução",
                "O professor pediu ajustes. Leia o parecer e envie uma nova versão.",
                "/aluno/fases/f/etapas/e/resultado", UUID.randomUUID());
    }
}

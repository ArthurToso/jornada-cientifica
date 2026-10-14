package br.ufpr.jornadacientifica.arquivo.aplicacao;

import br.ufpr.jornadacientifica.arquivo.api.ArquivoDTO;
import br.ufpr.jornadacientifica.comum.excecao.RecursoNaoEncontradoException;
import br.ufpr.jornadacientifica.identidade.IdentidadeFacade;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;
import org.springframework.mock.web.MockMultipartFile;

import java.io.ByteArrayInputStream;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Foto de perfil (JC0064): troca sem deixar orfao, remocao e leitura. */
class FotoDePerfilServiceTest {

    private final ArquivoService arquivoService = mock(ArquivoService.class);
    private final IdentidadeFacade identidadeFacade = mock(IdentidadeFacade.class);

    private final FotoDePerfilService service = new FotoDePerfilService(arquivoService, identidadeFacade);

    private final UUID usuarioId = UUID.randomUUID();
    private final MockMultipartFile foto = new MockMultipartFile("foto", "eu.png", "image/png", new byte[] {1});

    private ArquivoDTO arquivo(UUID id) {
        return new ArquivoDTO(id, "eu.png", "image/png", 1L, usuarioId);
    }

    /** A ordem garante que a foto nova existe antes de a antiga sumir. */
    @Test
    void trocaGuardaANovaApontaOUsuarioEApagaAAnterior() {
        UUID nova = UUID.randomUUID();
        UUID anterior = UUID.randomUUID();
        when(arquivoService.armazenarFotoDePerfil(foto, usuarioId)).thenReturn(arquivo(nova));
        when(identidadeFacade.trocarFotoDePerfil(usuarioId, nova)).thenReturn(Optional.of(anterior));

        service.trocar(usuarioId, foto);

        InOrder ordem = inOrder(arquivoService, identidadeFacade);
        ordem.verify(arquivoService).armazenarFotoDePerfil(foto, usuarioId);
        ordem.verify(identidadeFacade).trocarFotoDePerfil(usuarioId, nova);
        ordem.verify(arquivoService).remover(anterior);
    }

    @Test
    void primeiraFotoNaoApagaNada() {
        UUID nova = UUID.randomUUID();
        when(arquivoService.armazenarFotoDePerfil(foto, usuarioId)).thenReturn(arquivo(nova));
        when(identidadeFacade.trocarFotoDePerfil(usuarioId, nova)).thenReturn(Optional.empty());

        service.trocar(usuarioId, foto);

        verify(arquivoService, never()).remover(any());
    }

    /** Foto recusada (tipo ou tamanho): o usuario nem e tocado. */
    @Test
    void fotoRecusadaNaoMexeNoUsuario() {
        when(arquivoService.armazenarFotoDePerfil(foto, usuarioId))
                .thenThrow(new ArquivoInvalidoException("A foto precisa ser PNG ou JPEG."));

        assertThatThrownBy(() -> service.trocar(usuarioId, foto)).isInstanceOf(ArquivoInvalidoException.class);
        verify(identidadeFacade, never()).trocarFotoDePerfil(any(), any());
    }

    @Test
    void removerApagaOArquivoDaFoto() {
        UUID atual = UUID.randomUUID();
        when(identidadeFacade.removerFotoDePerfil(usuarioId)).thenReturn(Optional.of(atual));

        service.remover(usuarioId);

        verify(arquivoService).remover(atual);
    }

    @Test
    void removerSemFotoNaoFazNada() {
        when(identidadeFacade.removerFotoDePerfil(usuarioId)).thenReturn(Optional.empty());

        service.remover(usuarioId);

        verify(arquivoService, never()).remover(any());
    }

    @Test
    void abreAFotoDoUsuario() {
        UUID fotoId = UUID.randomUUID();
        when(identidadeFacade.obterFotoDePerfil(usuarioId)).thenReturn(Optional.of(fotoId));
        when(arquivoService.obterMetadado(fotoId)).thenReturn(Optional.of(arquivo(fotoId)));
        when(arquivoService.abrirConteudo(fotoId)).thenReturn(new ByteArrayInputStream(new byte[] {1}));

        FotoDePerfil aberta = service.abrir(usuarioId);

        assertThat(aberta.tipoConteudo()).isEqualTo("image/png");
        assertThat(aberta.tamanhoBytes()).isEqualTo(1L);
    }

    @Test
    void usuarioSemFotoE404() {
        when(identidadeFacade.obterFotoDePerfil(usuarioId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.abrir(usuarioId)).isInstanceOf(RecursoNaoEncontradoException.class);
    }
}

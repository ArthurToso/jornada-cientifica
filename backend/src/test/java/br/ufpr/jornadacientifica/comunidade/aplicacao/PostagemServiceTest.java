package br.ufpr.jornadacientifica.comunidade.aplicacao;

import br.ufpr.jornadacientifica.comum.excecao.RecursoNaoEncontradoException;
import br.ufpr.jornadacientifica.comunidade.api.NovaPostagemRequest;
import br.ufpr.jornadacientifica.comunidade.api.PostagemDTO;
import br.ufpr.jornadacientifica.comunidade.api.PostagemResumoDTO;
import br.ufpr.jornadacientifica.comunidade.dominio.Postagem;
import br.ufpr.jornadacientifica.comunidade.infra.ComentarioRepository;
import br.ufpr.jornadacientifica.comunidade.infra.PostagemRepository;
import br.ufpr.jornadacientifica.identidade.IdentidadeFacade;
import br.ufpr.jornadacientifica.jornada.JornadaFacade;
import br.ufpr.jornadacientifica.jornada.api.FaseResumoDTO;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;
import org.springframework.security.access.AccessDeniedException;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PostagemServiceTest {

    private static final String DELTA = "{\"ops\":[{\"insert\":\"Alguem ja fez a Fase 2?\\n\"}]}";

    private final PostagemRepository postagemRepository = mock(PostagemRepository.class);
    private final JornadaFacade jornadaFacade = mock(JornadaFacade.class);
    private final IdentidadeFacade identidadeFacade = mock(IdentidadeFacade.class);

    private final ComentarioRepository comentarioRepository = mock(ComentarioRepository.class);

    private final PostagemService service = new PostagemService(
            postagemRepository, comentarioRepository, jornadaFacade, identidadeFacade, new ObjectMapper());

    private final UUID autorId = UUID.randomUUID();
    private final FaseResumoDTO fase1 = new FaseResumoDTO(UUID.randomUUID(), 1, "Aprendiz de Titulo");
    private final FaseResumoDTO fase2 = new FaseResumoDTO(UUID.randomUUID(), 2, "Especialista em Introducao");

    @Test
    void publicaComOAutorDoTokenEDevolveNomesResolvidos() {
        when(jornadaFacade.existeFase(fase2.id())).thenReturn(true);
        when(jornadaFacade.listarResumosDasFases()).thenReturn(List.of(fase1, fase2));
        when(identidadeFacade.obterNomesDosUsuarios(any())).thenReturn(Map.of(autorId, "Ana Souza"));

        PostagemDTO postagem = service.publicar(
                autorId, new NovaPostagemRequest("Duvida", fase2.id(), DELTA));

        verify(postagemRepository).save(any(Postagem.class));
        assertThat(postagem.autorId()).isEqualTo(autorId);
        assertThat(postagem.nomeAutor()).isEqualTo("Ana Souza");
        assertThat(postagem.ordemFase()).isEqualTo(2);
        assertThat(postagem.nomeFase()).isEqualTo("Especialista em Introducao");
        assertThat(postagem.conteudo()).isEqualTo(DELTA);
    }

    @Test
    void recusaFaseInexistenteSemGravar() {
        UUID faseInventada = UUID.randomUUID();
        when(jornadaFacade.existeFase(faseInventada)).thenReturn(false);

        assertThatThrownBy(() -> service.publicar(
                autorId, new NovaPostagemRequest("Duvida", faseInventada, DELTA)))
                .isInstanceOf(PostagemInvalidaException.class)
                .hasMessageContaining("fase");
        verify(postagemRepository, never()).save(any());
    }

    @Test
    void recusaConteudoDoEditorVazioSemGravar() {
        String editorVazio = "{\"ops\":[{\"insert\":\"\\n\"}]}";

        assertThatThrownBy(() -> service.publicar(
                autorId, new NovaPostagemRequest("Duvida", fase1.id(), editorVazio)))
                .isInstanceOf(PostagemInvalidaException.class);
        verify(postagemRepository, never()).save(any());
    }

    @Test
    void listaNaOrdemDoRepositorioResolvendoNomesEmUmaChamadaSo() {
        UUID outroAutor = UUID.randomUUID();
        Postagem recente = Postagem.publicar(
                autorId, fase1.id(), "Recente", DELTA, Instant.parse("2026-10-10T12:00:00Z"));
        Postagem antiga = Postagem.publicar(
                outroAutor, fase2.id(), "Antiga", DELTA, Instant.parse("2026-10-01T12:00:00Z"));
        when(postagemRepository.findAllByOrderByPublicadaEmDesc()).thenReturn(List.of(recente, antiga));
        when(jornadaFacade.listarResumosDasFases()).thenReturn(List.of(fase1, fase2));
        when(identidadeFacade.obterNomesDosUsuarios(any()))
                .thenReturn(Map.of(autorId, "Ana Souza", outroAutor, "Bruno Lima"));

        List<PostagemResumoDTO> postagens = service.listar();

        assertThat(postagens).extracting(PostagemResumoDTO::titulo).containsExactly("Recente", "Antiga");
        assertThat(postagens).extracting(PostagemResumoDTO::nomeAutor).containsExactly("Ana Souza", "Bruno Lima");
        assertThat(postagens).extracting(PostagemResumoDTO::ordemFase).containsExactly(1, 2);
        verify(identidadeFacade, times(1)).obterNomesDosUsuarios(any());
    }

    @Test
    void listaComAutorDesconhecidoQuandoAIdentidadeNaoAcha() {
        Postagem postagem = Postagem.publicar(autorId, fase1.id(), "Titulo", DELTA, Instant.now());
        when(postagemRepository.findAllByOrderByPublicadaEmDesc()).thenReturn(List.of(postagem));
        when(jornadaFacade.listarResumosDasFases()).thenReturn(List.of(fase1));
        when(identidadeFacade.obterNomesDosUsuarios(any())).thenReturn(Map.of());

        List<PostagemResumoDTO> postagens = service.listar();

        assertThat(postagens.get(0).nomeAutor()).isEqualTo("Autor desconhecido");
    }

    @Test
    void obtemAPostagemCompleta() {
        Postagem postagem = Postagem.publicar(autorId, fase1.id(), "Titulo", DELTA, Instant.now());
        when(postagemRepository.findById(postagem.getId())).thenReturn(Optional.of(postagem));
        when(jornadaFacade.listarResumosDasFases()).thenReturn(List.of(fase1));
        when(identidadeFacade.obterNomesDosUsuarios(any())).thenReturn(Map.of(autorId, "Ana Souza"));

        PostagemDTO encontrada = service.obter(postagem.getId(), autorId, false);

        assertThat(encontrada.titulo()).isEqualTo("Titulo");
        assertThat(encontrada.conteudo()).isEqualTo(DELTA);
    }

    @Test
    void postagemInexistenteE404() {
        UUID inexistente = UUID.randomUUID();
        when(postagemRepository.findById(inexistente)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.obter(inexistente, autorId, false))
                .isInstanceOf(RecursoNaoEncontradoException.class);
    }

    // --- exclusao (JC0060) -----------------------------------------------------

    @Test
    void obterDizQueOAutorPodeExcluirEOutroAlunoNao() {
        Postagem postagem = Postagem.publicar(autorId, fase1.id(), "Titulo", DELTA, Instant.now());
        when(postagemRepository.findById(postagem.getId())).thenReturn(Optional.of(postagem));
        when(jornadaFacade.listarResumosDasFases()).thenReturn(List.of(fase1));
        when(identidadeFacade.obterNomesDosUsuarios(any())).thenReturn(Map.of());

        assertThat(service.obter(postagem.getId(), autorId, false).podeExcluir()).isTrue();
        assertThat(service.obter(postagem.getId(), UUID.randomUUID(), false).podeExcluir()).isFalse();
        assertThat(service.obter(postagem.getId(), UUID.randomUUID(), true).podeExcluir()).isTrue();
    }

    /** A ordem e o que a FK da V43 exige: comentarios antes da postagem. */
    @Test
    void autorExcluiAPostagemApagandoOsComentariosAntes() {
        Postagem postagem = Postagem.publicar(autorId, fase1.id(), "Titulo", DELTA, Instant.now());
        when(postagemRepository.findById(postagem.getId())).thenReturn(Optional.of(postagem));

        service.excluir(postagem.getId(), autorId, false);

        InOrder ordem = inOrder(comentarioRepository, postagemRepository);
        ordem.verify(comentarioRepository).deleteAllByPostagemId(postagem.getId());
        ordem.verify(postagemRepository).delete(postagem);
    }

    @Test
    void professorExcluiPostagemDeAluno() {
        Postagem postagem = Postagem.publicar(autorId, fase1.id(), "Titulo", DELTA, Instant.now());
        when(postagemRepository.findById(postagem.getId())).thenReturn(Optional.of(postagem));

        service.excluir(postagem.getId(), UUID.randomUUID(), true);

        verify(postagemRepository).delete(postagem);
    }

    @Test
    void outroAlunoNaoExcluiENadaEApagado() {
        Postagem postagem = Postagem.publicar(autorId, fase1.id(), "Titulo", DELTA, Instant.now());
        when(postagemRepository.findById(postagem.getId())).thenReturn(Optional.of(postagem));

        assertThatThrownBy(() -> service.excluir(postagem.getId(), UUID.randomUUID(), false))
                .isInstanceOf(AccessDeniedException.class);
        verify(comentarioRepository, never()).deleteAllByPostagemId(any());
        verify(postagemRepository, never()).delete(any());
    }

    @Test
    void excluirPostagemInexistenteE404() {
        UUID inexistente = UUID.randomUUID();
        when(postagemRepository.findById(inexistente)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.excluir(inexistente, autorId, true))
                .isInstanceOf(RecursoNaoEncontradoException.class);
    }
}

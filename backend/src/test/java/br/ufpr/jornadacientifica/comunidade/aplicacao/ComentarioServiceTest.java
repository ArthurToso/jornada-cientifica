package br.ufpr.jornadacientifica.comunidade.aplicacao;

import br.ufpr.jornadacientifica.comum.excecao.RecursoNaoEncontradoException;
import br.ufpr.jornadacientifica.comunidade.api.ComentarioDTO;
import br.ufpr.jornadacientifica.comunidade.api.NovoComentarioRequest;
import br.ufpr.jornadacientifica.comunidade.dominio.Comentario;
import br.ufpr.jornadacientifica.comunidade.infra.ComentarioRepository;
import br.ufpr.jornadacientifica.comunidade.infra.PostagemRepository;
import br.ufpr.jornadacientifica.identidade.IdentidadeFacade;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ComentarioServiceTest {

    private final ComentarioRepository comentarioRepository = mock(ComentarioRepository.class);
    private final PostagemRepository postagemRepository = mock(PostagemRepository.class);
    private final IdentidadeFacade identidadeFacade = mock(IdentidadeFacade.class);

    private final ComentarioService service =
            new ComentarioService(comentarioRepository, postagemRepository, identidadeFacade);

    private final UUID postagemId = UUID.randomUUID();
    private final UUID autorId = UUID.randomUUID();

    @Test
    void comentaComOAutorDoTokenEDevolveONome() {
        when(postagemRepository.existsById(postagemId)).thenReturn(true);
        when(identidadeFacade.obterNomesDosUsuarios(any())).thenReturn(Map.of(autorId, "Ana Souza"));

        ComentarioDTO comentario = service.comentar(autorId, postagemId, new NovoComentarioRequest(" Boa pergunta! "));

        verify(comentarioRepository).save(any(Comentario.class));
        assertThat(comentario.autorId()).isEqualTo(autorId);
        assertThat(comentario.postagemId()).isEqualTo(postagemId);
        assertThat(comentario.nomeAutor()).isEqualTo("Ana Souza");
        assertThat(comentario.conteudo()).isEqualTo("Boa pergunta!");
    }

    @Test
    void naoComentaEmPostagemInexistente() {
        when(postagemRepository.existsById(postagemId)).thenReturn(false);

        assertThatThrownBy(() -> service.comentar(autorId, postagemId, new NovoComentarioRequest("Oi")))
                .isInstanceOf(RecursoNaoEncontradoException.class);
        verify(comentarioRepository, never()).save(any());
    }

    @Test
    void recusaComentarioLongoDemaisSemGravar() {
        when(postagemRepository.existsById(postagemId)).thenReturn(true);

        assertThatThrownBy(() -> service.comentar(
                autorId, postagemId, new NovoComentarioRequest("a".repeat(501))))
                .isInstanceOf(ComentarioInvalidoException.class);
        verify(comentarioRepository, never()).save(any());
    }

    @Test
    void listaNaOrdemDoRepositorioComNomesEmUmaChamadaSo() {
        UUID outroAutor = UUID.randomUUID();
        Comentario primeiro = Comentario.comentar(
                postagemId, autorId, "Primeiro", Instant.parse("2026-10-13T10:00:00Z"));
        Comentario segundo = Comentario.comentar(
                postagemId, outroAutor, "Segundo", Instant.parse("2026-10-13T11:00:00Z"));
        when(postagemRepository.existsById(postagemId)).thenReturn(true);
        when(comentarioRepository.findAllByPostagemIdOrderByPublicadoEmAsc(postagemId))
                .thenReturn(List.of(primeiro, segundo));
        when(identidadeFacade.obterNomesDosUsuarios(any()))
                .thenReturn(Map.of(autorId, "Ana Souza", outroAutor, "Bruno Lima"));

        List<ComentarioDTO> comentarios = service.listar(postagemId, autorId, false);

        assertThat(comentarios).extracting(ComentarioDTO::conteudo).containsExactly("Primeiro", "Segundo");
        assertThat(comentarios).extracting(ComentarioDTO::nomeAutor).containsExactly("Ana Souza", "Bruno Lima");
        verify(identidadeFacade, times(1)).obterNomesDosUsuarios(any());
    }

    @Test
    void listarDePostagemInexistenteE404() {
        when(postagemRepository.existsById(postagemId)).thenReturn(false);

        assertThatThrownBy(() -> service.listar(postagemId, autorId, false))
                .isInstanceOf(RecursoNaoEncontradoException.class);
    }

    // --- exclusao (JC0060) -----------------------------------------------------

    @Test
    void listarDizQuemPodeExcluirCadaComentario() {
        UUID outroAutor = UUID.randomUUID();
        Comentario meu = Comentario.comentar(postagemId, autorId, "Meu", Instant.now());
        Comentario deOutro = Comentario.comentar(postagemId, outroAutor, "De outro", Instant.now());
        when(postagemRepository.existsById(postagemId)).thenReturn(true);
        when(comentarioRepository.findAllByPostagemIdOrderByPublicadoEmAsc(postagemId))
                .thenReturn(List.of(meu, deOutro));
        when(identidadeFacade.obterNomesDosUsuarios(any())).thenReturn(Map.of());

        List<ComentarioDTO> doAluno = service.listar(postagemId, autorId, false);
        List<ComentarioDTO> doProfessor = service.listar(postagemId, UUID.randomUUID(), true);

        assertThat(doAluno).extracting(ComentarioDTO::podeExcluir).containsExactly(true, false);
        assertThat(doProfessor).extracting(ComentarioDTO::podeExcluir).containsExactly(true, true);
    }

    @Test
    void autorExcluiOProprioComentario() {
        Comentario comentario = Comentario.comentar(postagemId, autorId, "Oi", Instant.now());
        when(comentarioRepository.findById(comentario.getId())).thenReturn(Optional.of(comentario));

        service.excluir(comentario.getId(), autorId, false);

        verify(comentarioRepository).delete(comentario);
    }

    @Test
    void professorExcluiComentarioDeAluno() {
        Comentario comentario = Comentario.comentar(postagemId, autorId, "Oi", Instant.now());
        when(comentarioRepository.findById(comentario.getId())).thenReturn(Optional.of(comentario));

        service.excluir(comentario.getId(), UUID.randomUUID(), true);

        verify(comentarioRepository).delete(comentario);
    }

    @Test
    void outroAlunoNaoExcluiComentario() {
        Comentario comentario = Comentario.comentar(postagemId, autorId, "Oi", Instant.now());
        when(comentarioRepository.findById(comentario.getId())).thenReturn(Optional.of(comentario));

        assertThatThrownBy(() -> service.excluir(comentario.getId(), UUID.randomUUID(), false))
                .isInstanceOf(AccessDeniedException.class);
        verify(comentarioRepository, never()).delete(any());
    }

    @Test
    void excluirComentarioInexistenteE404() {
        UUID inexistente = UUID.randomUUID();
        when(comentarioRepository.findById(inexistente)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.excluir(inexistente, autorId, true))
                .isInstanceOf(RecursoNaoEncontradoException.class);
    }
}

package br.ufpr.jornadacientifica.comunidade.api;

import br.ufpr.jornadacientifica.comunidade.aplicacao.ComentarioService;
import br.ufpr.jornadacientifica.comunidade.aplicacao.PostagemService;
import br.ufpr.jornadacientifica.identidade.api.UsuarioAutenticado;
import br.ufpr.jornadacientifica.jornada.api.FaseResumoDTO;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/** Forum da Comunidade. Aluno e professor usam as mesmas rotas: o forum e um so. */
@RestController
@RequestMapping("/api/comunidade")
public class ComunidadeController {

    private final PostagemService postagemService;
    private final ComentarioService comentarioService;

    public ComunidadeController(PostagemService postagemService, ComentarioService comentarioService) {
        this.postagemService = postagemService;
        this.comentarioService = comentarioService;
    }

    /** Cria uma postagem com titulo, fase relacionada e conteudo. RF42. */
    @PostMapping("/postagens")
    @PreAuthorize("hasAnyRole('ALUNO', 'PROFESSOR')")
    @ResponseStatus(HttpStatus.CREATED)
    public PostagemDTO publicar(
            @AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado,
            @Valid @RequestBody NovaPostagemRequest requisicao) {
        return postagemService.publicar(usuarioAutenticado.id(), usuarioAutenticado.ehProfessor(), requisicao);
    }

    /** Lista as postagens em ordem cronologica decrescente. RF43. */
    @GetMapping("/postagens")
    @PreAuthorize("hasAnyRole('ALUNO', 'PROFESSOR')")
    public List<PostagemResumoDTO> listar() {
        return postagemService.listar();
    }

    /**
     * Fases que podem ser escolhidas ao criar a postagem. RF42.
     *
     * Rota propria em vez de reaproveitar /api/fases/apresentacao: aquela e publica e
     * nao devolve o id da fase, que e o que a postagem guarda.
     */
    @GetMapping("/fases")
    @PreAuthorize("hasAnyRole('ALUNO', 'PROFESSOR')")
    public List<FaseResumoDTO> listarFases() {
        return postagemService.listarFases();
    }

    /** Mostra o conteudo completo da postagem selecionada. RF44. */
    @GetMapping("/postagens/{postagemId}")
    @PreAuthorize("hasAnyRole('ALUNO', 'PROFESSOR')")
    public PostagemDTO obter(
            @AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado,
            @PathVariable UUID postagemId) {
        return postagemService.obter(postagemId, usuarioAutenticado.id(), usuarioAutenticado.ehProfessor());
    }

    /**
     * Exclui a postagem e os comentarios dela. O autor exclui a propria (RF46); o
     * professor exclui qualquer uma (RF47). Outro usuario recebe 403.
     */
    @DeleteMapping("/postagens/{postagemId}")
    @PreAuthorize("hasAnyRole('ALUNO', 'PROFESSOR')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluirPostagem(
            @AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado,
            @PathVariable UUID postagemId) {
        postagemService.excluir(postagemId, usuarioAutenticado.id(), usuarioAutenticado.ehProfessor());
    }

    /**
     * Fixa ou desafixa a postagem no topo do forum. So professor; aluno recebe 403. RF61.
     */
    @PutMapping("/postagens/{postagemId}/fixacao")
    @PreAuthorize("hasRole('PROFESSOR')")
    public PostagemDTO definirFixacao(
            @AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado,
            @PathVariable UUID postagemId,
            @Valid @RequestBody FixacaoRequest requisicao) {
        return postagemService.definirFixacao(postagemId, requisicao.fixada(), usuarioAutenticado.id());
    }

    /** Comenta numa postagem, com texto de ate 500 caracteres. RF45, RF64. */
    @PostMapping("/postagens/{postagemId}/comentarios")
    @PreAuthorize("hasAnyRole('ALUNO', 'PROFESSOR')")
    @ResponseStatus(HttpStatus.CREATED)
    public ComentarioDTO comentar(
            @AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado,
            @PathVariable UUID postagemId,
            @Valid @RequestBody NovoComentarioRequest requisicao) {
        return comentarioService.comentar(usuarioAutenticado.id(), postagemId, requisicao);
    }

    /** Lista os comentarios da postagem, do mais antigo para o mais recente. RF45, RF65. */
    @GetMapping("/postagens/{postagemId}/comentarios")
    @PreAuthorize("hasAnyRole('ALUNO', 'PROFESSOR')")
    public List<ComentarioDTO> listarComentarios(
            @AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado,
            @PathVariable UUID postagemId) {
        return comentarioService.listar(postagemId, usuarioAutenticado.id(), usuarioAutenticado.ehProfessor());
    }

    /**
     * Exclui um comentario. O autor exclui o proprio (RF46); o professor exclui qualquer
     * um (RF47). Outro usuario recebe 403.
     */
    @DeleteMapping("/comentarios/{comentarioId}")
    @PreAuthorize("hasAnyRole('ALUNO', 'PROFESSOR')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluirComentario(
            @AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado,
            @PathVariable UUID comentarioId) {
        comentarioService.excluir(comentarioId, usuarioAutenticado.id(), usuarioAutenticado.ehProfessor());
    }
}

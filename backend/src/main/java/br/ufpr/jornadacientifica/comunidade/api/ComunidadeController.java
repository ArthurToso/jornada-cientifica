package br.ufpr.jornadacientifica.comunidade.api;

import br.ufpr.jornadacientifica.comunidade.aplicacao.PostagemService;
import br.ufpr.jornadacientifica.identidade.api.UsuarioAutenticado;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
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

    public ComunidadeController(PostagemService postagemService) {
        this.postagemService = postagemService;
    }

    /** Cria uma postagem com titulo, fase relacionada e conteudo. RF42. */
    @PostMapping("/postagens")
    @PreAuthorize("hasAnyRole('ALUNO', 'PROFESSOR')")
    @ResponseStatus(HttpStatus.CREATED)
    public PostagemDTO publicar(
            @AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado,
            @Valid @RequestBody NovaPostagemRequest requisicao) {
        return postagemService.publicar(usuarioAutenticado.id(), requisicao);
    }

    /** Lista as postagens em ordem cronologica decrescente. RF43. */
    @GetMapping("/postagens")
    @PreAuthorize("hasAnyRole('ALUNO', 'PROFESSOR')")
    public List<PostagemResumoDTO> listar() {
        return postagemService.listar();
    }

    /** Mostra o conteudo completo da postagem selecionada. RF44. */
    @GetMapping("/postagens/{postagemId}")
    @PreAuthorize("hasAnyRole('ALUNO', 'PROFESSOR')")
    public PostagemDTO obter(@PathVariable UUID postagemId) {
        return postagemService.obter(postagemId);
    }
}

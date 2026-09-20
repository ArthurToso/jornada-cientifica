package br.ufpr.jornadacientifica.identidade.api;

import br.ufpr.jornadacientifica.identidade.aplicacao.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    /**
     * Retorna os dados do usuario autenticado (aluno ou professor).
     * Sem codigo de RF: docs/requisitos.md ainda nao existe neste repositorio.
     */
    @GetMapping("/eu")
    @PreAuthorize("isAuthenticated()")
    public UsuarioDTO eu(@AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado) {
        return usuarioService.buscarPorId(usuarioAutenticado.id());
    }

    /**
     * Troca a senha do usuario autenticado, confirmando a senha atual. RF59.
     *
     * A conta alterada e sempre a do token: nao ha id na URL nem no corpo. 204 porque
     * nao ha o que devolver — a tela ja sabe o que pediu, e devolver o usuario aqui so
     * daria ao cliente uma copia que ele nao usa.
     */
    @PutMapping("/eu/senha")
    @PreAuthorize("isAuthenticated()")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void alterarSenha(
            @AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado,
            @Valid @RequestBody AlterarSenhaRequest requisicao) {
        usuarioService.alterarSenha(usuarioAutenticado.id(), requisicao);
    }
}

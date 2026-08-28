package br.ufpr.jornadacientifica.identidade.api;

import br.ufpr.jornadacientifica.identidade.aplicacao.UsuarioService;
import br.ufpr.jornadacientifica.identidade.infra.seguranca.UsuarioAutenticado;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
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
}

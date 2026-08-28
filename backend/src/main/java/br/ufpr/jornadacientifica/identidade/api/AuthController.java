package br.ufpr.jornadacientifica.identidade.api;

import br.ufpr.jornadacientifica.identidade.aplicacao.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * Autentica aluno ou professor por e-mail institucional e senha, devolvendo um JWT.
     * Endpoint publico (unico sem exigencia de autenticacao).
     * Sem codigo de RF: docs/requisitos.md ainda nao existe neste repositorio.
     */
    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest requisicao) {
        return authService.autenticar(requisicao);
    }
}

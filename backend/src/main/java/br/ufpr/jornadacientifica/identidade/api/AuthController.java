package br.ufpr.jornadacientifica.identidade.api;

import br.ufpr.jornadacientifica.identidade.aplicacao.AuthService;
import br.ufpr.jornadacientifica.identidade.aplicacao.CadastroService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final CadastroService cadastroService;

    public AuthController(AuthService authService, CadastroService cadastroService) {
        this.authService = authService;
        this.cadastroService = cadastroService;
    }

    /**
     * Autentica aluno ou professor por e-mail institucional e senha, devolvendo um JWT.
     * Endpoint publico (ver SecurityConfig).
     * Sem codigo de RF: docs/requisitos.md ainda nao existe neste repositorio.
     */
    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest requisicao) {
        return authService.autenticar(requisicao);
    }

    /**
     * Cria a conta de um novo aluno e ja devolve o JWT dele, para a tela de cadastro
     * seguir direto para a jornada. Endpoint publico (ver SecurityConfig).
     * Sem codigo de RF: docs/requisitos.md ainda nao existe neste repositorio.
     */
    @PostMapping("/cadastro")
    @ResponseStatus(HttpStatus.CREATED)
    public LoginResponse cadastrar(@Valid @RequestBody CadastroRequest requisicao) {
        return cadastroService.cadastrarAluno(requisicao);
    }
}

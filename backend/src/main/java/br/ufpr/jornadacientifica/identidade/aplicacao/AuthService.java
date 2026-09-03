package br.ufpr.jornadacientifica.identidade.aplicacao;

import br.ufpr.jornadacientifica.comum.excecao.CredenciaisInvalidasException;
import br.ufpr.jornadacientifica.identidade.api.LoginRequest;
import br.ufpr.jornadacientifica.identidade.api.LoginResponse;
import br.ufpr.jornadacientifica.identidade.api.UsuarioDTO;
import br.ufpr.jornadacientifica.identidade.dominio.Usuario;
import br.ufpr.jornadacientifica.identidade.infra.UsuarioRepository;
import br.ufpr.jornadacientifica.identidade.infra.seguranca.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Autentica um usuario por e-mail institucional e senha, emitindo um JWT.
 * Sem codigo de RF: docs/requisitos.md ainda nao existe neste repositorio.
 */
@Service
public class AuthService {

    private static final String MENSAGEM_CREDENCIAIS_INVALIDAS = "E-mail ou senha invalidos.";

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional(readOnly = true)
    public LoginResponse autenticar(LoginRequest requisicao) {
        // O e-mail e guardado na forma canonica (ver Usuario.normalizarEmail), entao a
        // busca precisa normalizar tambem: sem isso, quem se cadastrou digitando
        // "Ana@ufpr.br" nao encontraria a propria conta ao entrar com "ana@ufpr.br".
        String email = Usuario.normalizarEmail(requisicao.email());
        Usuario usuario = usuarioRepository.findByEmailInstitucional(email)
                .orElseThrow(() -> new CredenciaisInvalidasException(MENSAGEM_CREDENCIAIS_INVALIDAS));

        if (!passwordEncoder.matches(requisicao.senha(), usuario.getSenhaHash())) {
            throw new CredenciaisInvalidasException(MENSAGEM_CREDENCIAIS_INVALIDAS);
        }

        String token = jwtService.gerarToken(usuario);
        return new LoginResponse(token, UsuarioDTO.de(usuario));
    }
}

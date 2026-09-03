package br.ufpr.jornadacientifica.identidade.aplicacao;

import br.ufpr.jornadacientifica.identidade.api.CadastroRequest;
import br.ufpr.jornadacientifica.identidade.api.LoginResponse;
import br.ufpr.jornadacientifica.identidade.api.UsuarioDTO;
import br.ufpr.jornadacientifica.identidade.dominio.EmailJaCadastradoException;
import br.ufpr.jornadacientifica.identidade.dominio.Papel;
import br.ufpr.jornadacientifica.identidade.dominio.Usuario;
import br.ufpr.jornadacientifica.identidade.infra.UsuarioRepository;
import br.ufpr.jornadacientifica.identidade.infra.seguranca.JwtService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Cadastro publico de aluno. Devolve o mesmo LoginResponse do login: quem acabou de
 * criar a conta ja entra na plataforma, sem passar pela tela de login de novo.
 *
 * A jornada do aluno NAO e criada aqui. JornadaFacade.obterOuIniciarJornada cria a
 * jornada na primeira vez que o aluno abre o dashboard, e manter isso assim evita que o
 * modulo identidade passe a depender do modulo jornada so por causa do cadastro.
 *
 * Sem codigo de RF: docs/requisitos.md ainda nao existe neste repositorio.
 */
@Service
public class CadastroService {

    private static final String MENSAGEM_EMAIL_EM_USO = "Ja existe uma conta com este e-mail institucional.";

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public CadastroService(
            UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public LoginResponse cadastrarAluno(CadastroRequest requisicao) {
        String email = Usuario.normalizarEmail(requisicao.email());
        if (usuarioRepository.findByEmailInstitucional(email).isPresent()) {
            throw new EmailJaCadastradoException(MENSAGEM_EMAIL_EM_USO);
        }

        String senhaHash = passwordEncoder.encode(requisicao.senha());
        Usuario novoUsuario = new Usuario(requisicao.nomeCompleto().trim(), email, senhaHash, Papel.ALUNO);
        Usuario usuarioSalvo = salvarRecusandoEmailDuplicado(novoUsuario);

        String token = jwtService.gerarToken(usuarioSalvo);
        return new LoginResponse(token, UsuarioDTO.de(usuarioSalvo));
    }

    /**
     * Rede de seguranca para duas requisicoes com o mesmo e-mail chegando juntas: as
     * duas passam pela verificacao la em cima, e so uma sobrevive a constraint
     * uk_idt_usuario_email. Sem este tratamento, a perdedora receberia 500 em vez de 409.
     */
    private Usuario salvarRecusandoEmailDuplicado(Usuario usuario) {
        try {
            // saveAndFlush, e nao save: o INSERT precisa ir ao banco agora, para que a
            // violacao da constraint estoure dentro deste try. Com save() o Hibernate
            // pode adiar o INSERT ate o commit da transacao, ja fora deste metodo, e o
            // catch nunca rodaria.
            return usuarioRepository.saveAndFlush(usuario);
        } catch (DataIntegrityViolationException ex) {
            throw new EmailJaCadastradoException(MENSAGEM_EMAIL_EM_USO);
        }
    }
}

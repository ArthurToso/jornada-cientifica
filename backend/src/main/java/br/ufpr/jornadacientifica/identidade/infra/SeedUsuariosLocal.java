package br.ufpr.jornadacientifica.identidade.infra;

import br.ufpr.jornadacientifica.identidade.dominio.Papel;
import br.ufpr.jornadacientifica.identidade.dominio.Usuario;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Cria os usuarios de demonstracao no perfil local, se ainda nao existirem. Nao roda
 * em nenhum outro perfil — nao ha cadastro publico nesta etapa do projeto.
 */
@Component
@Profile("local")
// Roda antes de qualquer seed de demonstracao, que conta com estes usuarios.
@Order(1)
public class SeedUsuariosLocal implements ApplicationRunner {

    private static final String SENHA_PADRAO = "senha123";

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public SeedUsuariosLocal(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments args) {
        criarSeNaoExistir("Professor Demonstracao", "professor@ufpr.br", Papel.PROFESSOR);
        criarSeNaoExistir("Aluno Um", "aluno1@ufpr.br", Papel.ALUNO);
        criarSeNaoExistir("Aluno Dois", "aluno2@ufpr.br", Papel.ALUNO);
    }

    private void criarSeNaoExistir(String nomeCompleto, String email, Papel papel) {
        if (usuarioRepository.findByEmailInstitucional(email).isPresent()) {
            return;
        }
        String senhaHash = passwordEncoder.encode(SENHA_PADRAO);
        usuarioRepository.save(new Usuario(nomeCompleto, email, senhaHash, papel));
    }
}

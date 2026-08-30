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
 * Usuarios que so existem na carga de demonstracao: a professora que assina a
 * orientacao e os feedbacks, e o terceiro aluno que povoa a fila de avaliacao.
 *
 * aluno1 e aluno2 NAO sao criados aqui — eles ja vem de {@link SeedUsuariosLocal},
 * que roda antes (@Order). Este seed so acrescenta o que falta.
 *
 * {@code @Profile("local & demo")} e uma expressao de perfil: o bean so existe quando
 * os DOIS perfis estao ativos. Rodar so com {@code demo} nao faria sentido — nao
 * haveria catalogo nem aluno1/aluno2 para a demonstracao se apoiar.
 */
@Component
@Profile("local & demo")
@Order(10)
public class SeedDemoUsuarios implements ApplicationRunner {

    /** Mesma senha dos usuarios de local: a apresentacao digita isso na frente de todos. */
    private static final String SENHA_PADRAO = "senha123";

    public static final String EMAIL_PROFESSORA = "profa@ufpr.br";
    public static final String EMAIL_ALUNO_1 = "aluno1@ufpr.br";
    public static final String EMAIL_ALUNO_2 = "aluno2@ufpr.br";
    public static final String EMAIL_ALUNO_3 = "aluno3@ufpr.br";

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public SeedDemoUsuarios(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments args) {
        criarSeNaoExistir("Profa. Dra. Helena Marques", EMAIL_PROFESSORA, Papel.PROFESSOR);
        criarSeNaoExistir("Bruno Carvalho", EMAIL_ALUNO_3, Papel.ALUNO);
    }

    private void criarSeNaoExistir(String nomeCompleto, String email, Papel papel) {
        if (usuarioRepository.findByEmailInstitucional(email).isPresent()) {
            return;
        }
        String senhaHash = passwordEncoder.encode(SENHA_PADRAO);
        usuarioRepository.save(new Usuario(nomeCompleto, email, senhaHash, papel));
    }
}

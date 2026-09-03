package br.ufpr.jornadacientifica.identidade.aplicacao;

import br.ufpr.jornadacientifica.identidade.api.CadastroRequest;
import br.ufpr.jornadacientifica.identidade.api.LoginResponse;
import br.ufpr.jornadacientifica.identidade.dominio.EmailJaCadastradoException;
import br.ufpr.jornadacientifica.identidade.dominio.Papel;
import br.ufpr.jornadacientifica.identidade.dominio.Usuario;
import br.ufpr.jornadacientifica.identidade.infra.UsuarioRepository;
import br.ufpr.jornadacientifica.identidade.infra.seguranca.JwtService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Cobre as regras do cadastro publico: papel fixo, e-mail unico e senha nunca em texto puro. */
class CadastroServiceTest {

    private final UsuarioRepository usuarioRepository = mock(UsuarioRepository.class);
    private final PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
    private final JwtService jwtService = mock(JwtService.class);

    private final CadastroService cadastroService =
            new CadastroService(usuarioRepository, passwordEncoder, jwtService);

    private final CadastroRequest requisicao =
            new CadastroRequest("  Ana Maria Silva  ", "Ana.Silva@UFPR.br", "senha-bem-forte");

    @Test
    void deveCriarSempreComPapelAlunoEComOEmailNormalizado() {
        prepararCadastroBemSucedido();

        cadastroService.cadastrarAluno(requisicao);

        Usuario salvo = capturarUsuarioSalvo();
        assertThat(salvo.getPapel()).isEqualTo(Papel.ALUNO);
        assertThat(salvo.getEmailInstitucional()).isEqualTo("ana.silva@ufpr.br");
        assertThat(salvo.getNomeCompleto()).isEqualTo("Ana Maria Silva");
    }

    @Test
    void deveGuardarOHashDaSenhaENuncaASenhaDigitada() {
        prepararCadastroBemSucedido();

        cadastroService.cadastrarAluno(requisicao);

        Usuario salvo = capturarUsuarioSalvo();
        assertThat(salvo.getSenhaHash()).isEqualTo("hash-da-senha");
        assertThat(salvo.getSenhaHash()).isNotEqualTo("senha-bem-forte");
    }

    @Test
    void deveDevolverTokenEUsuarioParaOAlunoJaEntrarLogado() {
        prepararCadastroBemSucedido();

        LoginResponse resposta = cadastroService.cadastrarAluno(requisicao);

        assertThat(resposta.token()).isEqualTo("token-jwt-fake");
        assertThat(resposta.usuario().emailInstitucional()).isEqualTo("ana.silva@ufpr.br");
        assertThat(resposta.usuario().papel()).isEqualTo(Papel.ALUNO.name());
    }

    @Test
    void deveRecusarEmailQueJaTemContaMesmoEscritoComMaiusculas() {
        Usuario jaExistente = new Usuario("Ana Maria Silva", "ana.silva@ufpr.br", "hash", Papel.ALUNO);
        when(usuarioRepository.findByEmailInstitucional("ana.silva@ufpr.br"))
                .thenReturn(Optional.of(jaExistente));

        assertThatThrownBy(() -> cadastroService.cadastrarAluno(requisicao))
                .isInstanceOf(EmailJaCadastradoException.class);

        verify(usuarioRepository, never()).saveAndFlush(any());
    }

    /**
     * Duas requisicoes com o mesmo e-mail chegando juntas: as duas passam pela consulta
     * inicial e a constraint uk_idt_usuario_email barra a segunda. Tem que virar 409
     * (EmailJaCadastradoException), nao o 500 que um DataIntegrityViolationException solto daria.
     */
    @Test
    void deveTraduzirViolacaoDaConstraintDeEmailEmConflito() {
        when(usuarioRepository.findByEmailInstitucional("ana.silva@ufpr.br")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("senha-bem-forte")).thenReturn("hash-da-senha");
        when(usuarioRepository.saveAndFlush(any()))
                .thenThrow(new DataIntegrityViolationException("uk_idt_usuario_email"));

        assertThatThrownBy(() -> cadastroService.cadastrarAluno(requisicao))
                .isInstanceOf(EmailJaCadastradoException.class);
    }

    private void prepararCadastroBemSucedido() {
        when(usuarioRepository.findByEmailInstitucional("ana.silva@ufpr.br")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("senha-bem-forte")).thenReturn("hash-da-senha");
        // O repository devolve o que recebeu: aqui nao ha banco para gerar nada novo.
        when(usuarioRepository.saveAndFlush(any())).thenAnswer(chamada -> chamada.getArgument(0));
        when(jwtService.gerarToken(any())).thenReturn("token-jwt-fake");
    }

    private Usuario capturarUsuarioSalvo() {
        ArgumentCaptor<Usuario> capturador = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).saveAndFlush(capturador.capture());
        return capturador.getValue();
    }
}

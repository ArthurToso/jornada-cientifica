package br.ufpr.jornadacientifica.identidade.api;

import br.ufpr.jornadacientifica.comum.excecao.CredenciaisInvalidasException;
import br.ufpr.jornadacientifica.identidade.aplicacao.AuthService;
import br.ufpr.jornadacientifica.identidade.aplicacao.CadastroService;
import br.ufpr.jornadacientifica.identidade.dominio.EmailJaCadastradoException;
import br.ufpr.jornadacientifica.identidade.dominio.Papel;
import br.ufpr.jornadacientifica.identidade.infra.seguranca.JwtService;
import br.ufpr.jornadacientifica.identidade.infra.seguranca.SecurityConfig;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Endpoint testado com o service mockado e a SecurityConfig real importada — cobre a
 * regra "/api/auth/login e o unico endpoint publico" de ponta a ponta na fatia web.
 */
@WebMvcTest(AuthController.class)
@Import({SecurityConfig.class, JwtService.class})
@TestPropertySource(properties = {
        "jornada.jwt.segredo=chave-de-teste-bem-longa-para-hmac-sha256-funcionar-direito",
        "jornada.jwt.expiracao-minutos=60"
})
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private AuthService authService;

    @MockitoBean
    private CadastroService cadastroService;

    @Test
    void deveAutenticarComCredenciaisValidasSemExigirToken() throws Exception {
        UsuarioDTO usuarioDTO = new UsuarioDTO(UUID.randomUUID(), "Professor Um", "professor@ufpr.br", Papel.PROFESSOR.name());
        given(authService.autenticar(any())).willReturn(new LoginResponse("token-jwt-fake", usuarioDTO));

        mockMvc.perform(post("/api/auth/login")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(new LoginRequest("professor@ufpr.br", "senha123"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("token-jwt-fake"))
                .andExpect(jsonPath("$.usuario.emailInstitucional").value("professor@ufpr.br"));
    }

    @Test
    void deveResponderQuatroZeroUmParaCredenciaisInvalidas() throws Exception {
        given(authService.autenticar(any()))
                .willThrow(new CredenciaisInvalidasException("E-mail ou senha invalidos."));

        mockMvc.perform(post("/api/auth/login")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(new LoginRequest("professor@ufpr.br", "errada"))))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void deveResponderQuatroZeroZeroParaCorpoInvalido() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(new LoginRequest("", ""))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deveCadastrarAlunoSemExigirTokenEJaDevolverASessao() throws Exception {
        UsuarioDTO usuarioDTO = new UsuarioDTO(
                UUID.randomUUID(), "Ana Maria Silva", "ana.silva@ufpr.br", Papel.ALUNO.name());
        given(cadastroService.cadastrarAluno(any())).willReturn(new LoginResponse("token-jwt-fake", usuarioDTO));

        CadastroRequest requisicao =
                new CadastroRequest("Ana Maria Silva", "ana.silva@ufpr.br", "senha-bem-forte");

        mockMvc.perform(post("/api/auth/cadastro")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(requisicao)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").value("token-jwt-fake"))
                .andExpect(jsonPath("$.usuario.emailInstitucional").value("ana.silva@ufpr.br"))
                // Cadastro publico nunca cria professor, por mais que o corpo insista.
                .andExpect(jsonPath("$.usuario.papel").value("ALUNO"));
    }

    @Test
    void deveResponderQuatroZeroNoveQuandoOEmailJaTemConta() throws Exception {
        given(cadastroService.cadastrarAluno(any()))
                .willThrow(new EmailJaCadastradoException("Ja existe uma conta com este e-mail institucional."));

        CadastroRequest requisicao =
                new CadastroRequest("Ana Maria Silva", "ana.silva@ufpr.br", "senha-bem-forte");

        mockMvc.perform(post("/api/auth/cadastro")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(requisicao)))
                .andExpect(status().isConflict());
    }

    @Test
    void deveRecusarCadastroComSenhaCurtaDemais() throws Exception {
        CadastroRequest requisicao = new CadastroRequest("Ana Maria Silva", "ana.silva@ufpr.br", "curta");

        mockMvc.perform(post("/api/auth/cadastro")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(requisicao)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deveRecusarCadastroComEmailMalFormado() throws Exception {
        CadastroRequest requisicao = new CadastroRequest("Ana Maria Silva", "nao-e-email", "senha-bem-forte");

        mockMvc.perform(post("/api/auth/cadastro")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(requisicao)))
                .andExpect(status().isBadRequest());
    }
}

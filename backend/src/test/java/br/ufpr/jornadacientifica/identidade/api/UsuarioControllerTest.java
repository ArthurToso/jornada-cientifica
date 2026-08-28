package br.ufpr.jornadacientifica.identidade.api;

import br.ufpr.jornadacientifica.identidade.aplicacao.UsuarioService;
import br.ufpr.jornadacientifica.identidade.dominio.Papel;
import br.ufpr.jornadacientifica.identidade.dominio.Usuario;
import br.ufpr.jornadacientifica.identidade.infra.seguranca.JwtService;
import br.ufpr.jornadacientifica.identidade.infra.seguranca.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Cobre o filtro JWT e o @PreAuthorize funcionando na fatia web: sem token ou com
 * token invalido, 401; com token valido (de aluno ou professor), 200.
 */
@WebMvcTest(UsuarioController.class)
@Import({SecurityConfig.class, JwtService.class})
@TestPropertySource(properties = {
        "jornada.jwt.segredo=chave-de-teste-bem-longa-para-hmac-sha256-funcionar-direito",
        "jornada.jwt.expiracao-minutos=60"
})
class UsuarioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private UsuarioService usuarioService;

    @Test
    void deveResponderQuatroZeroUmSemToken() throws Exception {
        mockMvc.perform(get("/api/usuarios/eu"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void deveResponderQuatroZeroUmComTokenInvalido() throws Exception {
        mockMvc.perform(get("/api/usuarios/eu").header("Authorization", "Bearer token-invalido"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void deveRetornarDadosDoAlunoAutenticado() throws Exception {
        Usuario aluno = new Usuario("Aluno Um", "aluno1@ufpr.br", "hash", Papel.ALUNO);
        String token = jwtService.gerarToken(aluno);
        given(usuarioService.buscarPorId(any()))
                .willReturn(new UsuarioDTO(aluno.getId(), "Aluno Um", "aluno1@ufpr.br", "ALUNO"));

        mockMvc.perform(get("/api/usuarios/eu").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.emailInstitucional").value("aluno1@ufpr.br"))
                .andExpect(jsonPath("$.papel").value("ALUNO"));
    }

    @Test
    void deveRetornarDadosDoProfessorAutenticado() throws Exception {
        Usuario professor = new Usuario("Professor Um", "professor@ufpr.br", "hash", Papel.PROFESSOR);
        String token = jwtService.gerarToken(professor);
        given(usuarioService.buscarPorId(any()))
                .willReturn(new UsuarioDTO(professor.getId(), "Professor Um", "professor@ufpr.br", "PROFESSOR"));

        mockMvc.perform(get("/api/usuarios/eu").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.papel").value("PROFESSOR"));
    }
}

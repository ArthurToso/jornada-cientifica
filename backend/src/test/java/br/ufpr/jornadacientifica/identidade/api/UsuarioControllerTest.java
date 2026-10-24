package br.ufpr.jornadacientifica.identidade.api;

import br.ufpr.jornadacientifica.identidade.aplicacao.UsuarioService;
import br.ufpr.jornadacientifica.identidade.dominio.Papel;
import br.ufpr.jornadacientifica.identidade.dominio.SenhaAtualIncorretaException;
import br.ufpr.jornadacientifica.identidade.dominio.Usuario;
import br.ufpr.jornadacientifica.identidade.infra.seguranca.JwtService;
import br.ufpr.jornadacientifica.identidade.infra.seguranca.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Cobre o filtro JWT e o @PreAuthorize funcionando na fatia web: sem token ou com
 * token invalido, 401; com token valido (de aluno ou professor), 200.
 *
 * Cobre tambem a troca de senha (RF59): a conta alterada sai do token, a senha atual
 * errada e 400 e a validacao do corpo barra antes de o servico ser chamado.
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

    @Test
    void deveTrocarASenhaDoUsuarioAutenticado() throws Exception {
        Usuario aluno = new Usuario("Aluno Um", "aluno1@ufpr.br", "hash", Papel.ALUNO);
        String token = jwtService.gerarToken(aluno);

        mockMvc.perform(put("/api/usuarios/eu/senha")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo("senha-atual-ok", "senha-nova-bem-forte")))
                .andExpect(status().isNoContent());

        // O id vem do token, e nao do corpo: e assim que a conta alterada e sempre a
        // de quem chamou.
        verify(usuarioService).alterarSenha(eq(aluno.getId()), any());
    }

    @Test
    void deveResponderQuatroZeroZeroQuandoASenhaAtualNaoConfere() throws Exception {
        Usuario aluno = new Usuario("Aluno Um", "aluno1@ufpr.br", "hash", Papel.ALUNO);
        String token = jwtService.gerarToken(aluno);
        willThrow(new SenhaAtualIncorretaException()).given(usuarioService).alterarSenha(any(), any());

        // 400, e nao 401: o 401 faria o interceptor do frontend derrubar a sessao de
        // quem so errou a senha atual.
        mockMvc.perform(put("/api/usuarios/eu/senha")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo("senha-errada", "senha-nova-bem-forte")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deveRecusarNovaSenhaCurtaAntesDeChegarAoServico() throws Exception {
        Usuario aluno = new Usuario("Aluno Um", "aluno1@ufpr.br", "hash", Papel.ALUNO);
        String token = jwtService.gerarToken(aluno);

        mockMvc.perform(put("/api/usuarios/eu/senha")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo("senha-atual-ok", "curta")))
                .andExpect(status().isBadRequest());

        verify(usuarioService, never()).alterarSenha(any(), any());
    }

    // --- alterar o nome (RF57, RF60) -----------------------------------------------

    @Test
    void professorTambemAlteraOProprioNome() throws Exception {
        Usuario professor = new Usuario("Professora Ana", "ana@ufpr.br", "hash", Papel.PROFESSOR);
        String token = jwtService.gerarToken(professor);
        given(usuarioService.alterarNome(eq(professor.getId()), any())).willReturn(
                new UsuarioDTO(professor.getId(), "Ana Maria Souza", "ana@ufpr.br", "PROFESSOR"));

        mockMvc.perform(put("/api/usuarios/eu/nome")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nomeCompleto\":\"Ana Maria Souza\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nomeCompleto").value("Ana Maria Souza"));
    }

    /**
     * RF60: um e-mail mandado no corpo nao chega ao servico. O request nao tem esse campo,
     * entao o servico recebe so o nome, e a conta alterada e a do token.
     */
    @Test
    void emailNoCorpoEIgnorado() throws Exception {
        Usuario aluno = new Usuario("Aluno Um", "aluno1@ufpr.br", "hash", Papel.ALUNO);
        String token = jwtService.gerarToken(aluno);

        mockMvc.perform(put("/api/usuarios/eu/nome")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nomeCompleto\":\"Aluno Renomeado\",\"emailInstitucional\":\"outro@ufpr.br\"}"))
                .andExpect(status().isOk());

        verify(usuarioService).alterarNome(eq(aluno.getId()), eq(new AlterarNomeRequest("Aluno Renomeado")));
    }

    @Test
    void recusaNomeEmBrancoOuLongoDemaisAntesDoServico() throws Exception {
        Usuario aluno = new Usuario("Aluno Um", "aluno1@ufpr.br", "hash", Papel.ALUNO);
        String token = jwtService.gerarToken(aluno);

        mockMvc.perform(put("/api/usuarios/eu/nome")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nomeCompleto\":\"   \"}"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(put("/api/usuarios/eu/nome")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nomeCompleto\":\"" + "a".repeat(151) + "\"}"))
                .andExpect(status().isBadRequest());

        verify(usuarioService, never()).alterarNome(any(), any());
    }

    @Test
    void naoAlteraNomeSemToken() throws Exception {
        mockMvc.perform(put("/api/usuarios/eu/nome")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nomeCompleto\":\"Qualquer\"}"))
                .andExpect(status().isUnauthorized());

        verify(usuarioService, never()).alterarNome(any(), any());
    }

    @Test
    void naoDeveTrocarSenhaSemToken() throws Exception {
        mockMvc.perform(put("/api/usuarios/eu/senha")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo("senha-atual-ok", "senha-nova-bem-forte")))
                .andExpect(status().isUnauthorized());

        verify(usuarioService, never()).alterarSenha(any(), any());
    }

    private String corpo(String senhaAtual, String novaSenha) {
        return "{\"senhaAtual\":\"" + senhaAtual + "\",\"novaSenha\":\"" + novaSenha + "\"}";
    }

    // --- telefone de WhatsApp (RF83) ---

    @Test
    void professorGravaOTelefone() throws Exception {
        Usuario professor = new Usuario("Maria Silva", "maria@ufpr.br", "hash", Papel.PROFESSOR);
        String token = jwtService.gerarToken(professor);
        given(usuarioService.definirTelefoneWhatsapp(eq(professor.getId()), eq("(41) 99999-8888")))
                .willReturn("5541999998888");

        mockMvc.perform(put("/api/usuarios/eu/whatsapp")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"telefone\":\"(41) 99999-8888\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.telefone").value("5541999998888"));
    }

    @Test
    void professorRemoveOTelefone() throws Exception {
        Usuario professor = new Usuario("Maria Silva", "maria@ufpr.br", "hash", Papel.PROFESSOR);
        String token = jwtService.gerarToken(professor);

        mockMvc.perform(delete("/api/usuarios/eu/whatsapp").header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());
        verify(usuarioService).removerTelefoneWhatsapp(professor.getId());
    }

    /** O criterio da issue: aluno que tenta gravar telefone recebe 403. */
    @Test
    void alunoNaoGravaTelefone() throws Exception {
        Usuario aluno = new Usuario("Aluno Um", "aluno1@ufpr.br", "hash", Papel.ALUNO);
        String token = jwtService.gerarToken(aluno);

        mockMvc.perform(put("/api/usuarios/eu/whatsapp")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"telefone\":\"41999998888\"}"))
                .andExpect(status().isForbidden());
        verify(usuarioService, never()).definirTelefoneWhatsapp(any(), any());
    }

    /** O telefone e dado pessoal: o /eu, que tambem serve ao login, nao o devolve. */
    @Test
    void oEuNaoTrazOTelefone() throws Exception {
        Usuario professor = new Usuario("Maria Silva", "maria@ufpr.br", "hash", Papel.PROFESSOR);
        String token = jwtService.gerarToken(professor);
        given(usuarioService.buscarPorId(any()))
                .willReturn(new UsuarioDTO(professor.getId(), "Maria Silva", "maria@ufpr.br", "PROFESSOR"));

        mockMvc.perform(get("/api/usuarios/eu").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.telefoneWhatsapp").doesNotExist())
                .andExpect(jsonPath("$.telefone").doesNotExist());
    }
}

package br.ufpr.jornadacientifica.comum.api;

import br.ufpr.jornadacientifica.identidade.dominio.Papel;
import br.ufpr.jornadacientifica.identidade.dominio.Usuario;
import br.ufpr.jornadacientifica.identidade.infra.seguranca.JwtService;
import br.ufpr.jornadacientifica.identidade.infra.seguranca.SecurityConfig;
import br.ufpr.jornadacientifica.notificacao.api.NotificacaoController;
import br.ufpr.jornadacientifica.notificacao.aplicacao.NotificacaoService;
import br.ufpr.jornadacientifica.turma.api.TurmaController;
import br.ufpr.jornadacientifica.turma.aplicacao.MatriculaService;
import br.ufpr.jornadacientifica.turma.aplicacao.TurmaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * JC0091: uma entrada invalida responde o status que descreve o erro, e nao 500.
 *
 * Usa dois controllers reais (turmas e notificacoes) so como alvo das requisicoes; o
 * que esta sob teste e o GlobalExceptionHandler, que o @WebMvcTest carrega sozinho por
 * ser um @RestControllerAdvice.
 */
@WebMvcTest({TurmaController.class, NotificacaoController.class})
@Import({SecurityConfig.class, JwtService.class})
@TestPropertySource(properties = {
        "jornada.jwt.segredo=chave-de-teste-bem-longa-para-hmac-sha256-funcionar-direito",
        "jornada.jwt.expiracao-minutos=60"
})
class GlobalExceptionHandlerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private TurmaService turmaService;

    @MockitoBean
    private MatriculaService matriculaService;

    @MockitoBean
    private NotificacaoService notificacaoService;

    private String tokenDoProfessor;

    @BeforeEach
    void autenticar() {
        Usuario professor = new Usuario("Professora Ana", "ana@ufpr.br", "hash", Papel.PROFESSOR);
        tokenDoProfessor = "Bearer " + jwtService.gerarToken(professor);
    }

    @Test
    void rotaInexistenteResponde404() throws Exception {
        mockMvc.perform(get("/api/rota-que-nunca-existiu").header("Authorization", tokenDoProfessor))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Rota nao encontrada."));
    }

    /** Sem token, a seguranca responde antes de o Spring procurar a rota. */
    @Test
    void rotaInexistenteSemTokenContinua401() throws Exception {
        mockMvc.perform(get("/api/rota-que-nunca-existiu"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void metodoErradoResponde405() throws Exception {
        mockMvc.perform(delete("/api/professor/turmas").header("Authorization", tokenDoProfessor))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.detail").value("Metodo DELETE nao e aceito nesta rota."));
    }

    @Test
    void uuidMalformadoNoCaminhoResponde400() throws Exception {
        mockMvc.perform(get("/api/professor/turmas/nao-e-uuid").header("Authorization", tokenDoProfessor))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Valor invalido para o parametro turmaId."));
    }

    @Test
    void parametroDeTipoErradoNaQueryResponde400() throws Exception {
        mockMvc.perform(get("/api/notificacoes?pagina=abc").header("Authorization", tokenDoProfessor))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Valor invalido para o parametro pagina."));
    }

    @Test
    void jsonQuebradoResponde400() throws Exception {
        mockMvc.perform(post("/api/professor/turmas")
                        .header("Authorization", tokenDoProfessor)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{nome:"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("O corpo da requisicao nao e um JSON valido para esta rota."));
    }

    @Test
    void tipoDeConteudoErradoResponde415() throws Exception {
        mockMvc.perform(post("/api/professor/turmas")
                        .header("Authorization", tokenDoProfessor)
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("x"))
                .andExpect(status().isUnsupportedMediaType());
    }

    /** O que nao tem tratador proprio continua 500, sem revelar a causa. */
    @Test
    void erroInesperadoContinua500() throws Exception {
        given(turmaService.listarDoProfessor(any())).willThrow(new IllegalStateException("detalhe interno"));

        mockMvc.perform(get("/api/professor/turmas").header("Authorization", tokenDoProfessor))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.detail").value("Erro interno inesperado."));
    }
}

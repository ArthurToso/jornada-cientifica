package br.ufpr.jornadacientifica.submissao.api;

import br.ufpr.jornadacientifica.identidade.dominio.Papel;
import br.ufpr.jornadacientifica.identidade.dominio.Usuario;
import br.ufpr.jornadacientifica.identidade.infra.seguranca.JwtService;
import br.ufpr.jornadacientifica.identidade.infra.seguranca.SecurityConfig;
import br.ufpr.jornadacientifica.submissao.aplicacao.AvaliacaoService;
import br.ufpr.jornadacientifica.submissao.aplicacao.FeedbackService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Cobre a listagem de avaliacoes ja realizadas na fatia web: quem nao e professor nao
 * entra (regra 6) e o professorId usado na consulta e o do token, nunca um id vindo
 * da requisicao.
 */
@WebMvcTest(AvaliacaoController.class)
@Import({SecurityConfig.class, JwtService.class})
@TestPropertySource(properties = {
        "jornada.jwt.segredo=chave-de-teste-bem-longa-para-hmac-sha256-funcionar-direito",
        "jornada.jwt.expiracao-minutos=60"
})
class AvaliacaoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private AvaliacaoService avaliacaoService;

    @MockitoBean
    private FeedbackService feedbackService;

    @Test
    void deveResponderQuatroZeroUmSemToken() throws Exception {
        mockMvc.perform(get("/api/avaliacao/avaliadas"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void deveRecusarAlunoNaListaDeAvaliadas() throws Exception {
        Usuario aluno = new Usuario("Aluno Um", "aluno1@ufpr.br", "hash", Papel.ALUNO);
        String token = jwtService.gerarToken(aluno);

        mockMvc.perform(get("/api/avaliacao/avaliadas").header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void deveListarAsAvaliacoesDoProfessorAutenticado() throws Exception {
        Usuario professor = new Usuario("Professora Ana", "ana@ufpr.br", "hash", Papel.PROFESSOR);
        String token = jwtService.gerarToken(professor);

        AvaliacaoRealizadaDTO avaliada = new AvaliacaoRealizadaDTO(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Titulo do Artigo",
                "Aluno Um",
                2,
                Instant.parse("2026-08-29T12:00:00Z"),
                "APROVADO",
                "Ficou bom.",
                Instant.parse("2026-08-30T12:00:00Z"));
        given(avaliacaoService.listarAvaliadasPor(professor.getId())).willReturn(List.of(avaliada));

        mockMvc.perform(get("/api/avaliacao/avaliadas").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].decisao").value("APROVADO"))
                .andExpect(jsonPath("$[0].alunoNome").value("Aluno Um"))
                .andExpect(jsonPath("$[0].numeroVersao").value(2));
    }
}

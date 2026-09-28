package br.ufpr.jornadacientifica.gamificacao.api;

import br.ufpr.jornadacientifica.gamificacao.aplicacao.BeneficiosDoAlunoService;
import br.ufpr.jornadacientifica.gamificacao.aplicacao.ConquistasService;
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

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Cobre a tela de conquistas na fatia web: quem nao e aluno nao entra (regra 6) e o
 * alunoId usado na consulta e o do token, nunca um id vindo da requisicao.
 */
@WebMvcTest(ConquistasController.class)
@Import({SecurityConfig.class, JwtService.class})
@TestPropertySource(properties = {
        "jornada.jwt.segredo=chave-de-teste-bem-longa-para-hmac-sha256-funcionar-direito",
        "jornada.jwt.expiracao-minutos=60"
})
class ConquistasControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private ConquistasService conquistasService;

    @MockitoBean
    private BeneficiosDoAlunoService beneficiosDoAlunoService;

    // --- beneficios da fase (RF13, RF77) -------------------------------------

    @Test
    void listaOsBeneficiosDaFaseParaOAlunoDoToken() throws Exception {
        Usuario aluno = new Usuario("Aluno Um", "aluno1@ufpr.br", "hash", Papel.ALUNO);
        String token = jwtService.gerarToken(aluno);
        UUID faseId = UUID.randomUUID();
        given(beneficiosDoAlunoService.listarDaFase(eq(aluno.getId()), eq(faseId))).willReturn(List.of(
                new BeneficioDaFaseDTO(UUID.randomUUID(), "Ponto extra", "Meio ponto.", null, false)));

        mockMvc.perform(get("/api/gamificacao/fases/" + faseId + "/beneficios")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].titulo").value("Ponto extra"))
                .andExpect(jsonPath("$[0].conquistado").value(false));
    }

    @Test
    void professorNaoUsaARotaDeBeneficiosDoAluno() throws Exception {
        Usuario professor = new Usuario("Professora Ana", "ana@ufpr.br", "hash", Papel.PROFESSOR);
        String token = jwtService.gerarToken(professor);

        mockMvc.perform(get("/api/gamificacao/fases/" + UUID.randomUUID() + "/beneficios")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void deveResponderQuatroZeroUmSemToken() throws Exception {
        mockMvc.perform(get("/api/gamificacao/conquistas"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void deveRecusarProfessorNaTelaDeConquistasDoAluno() throws Exception {
        Usuario professor = new Usuario("Professora Ana", "ana@ufpr.br", "hash", Papel.PROFESSOR);
        String token = jwtService.gerarToken(professor);

        mockMvc.perform(get("/api/gamificacao/conquistas").header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void deveDevolverXpNivelEEmblemasDoAlunoAutenticado() throws Exception {
        Usuario aluno = new Usuario("Aluno Um", "aluno1@ufpr.br", "hash", Papel.ALUNO);
        String token = jwtService.gerarToken(aluno);

        ConquistasDTO conquistas = new ConquistasDTO(
                UUID.randomUUID(),
                90,
                new ProgressoDeNivelDTO(2, "Aprendiz", 70, 200, "Pesquisador", 110, 15),
                List.of(
                        new NivelDTO(1, "Iniciante", 0),
                        new NivelDTO(2, "Aprendiz", 70),
                        new NivelDTO(3, "Pesquisador", 200)),
                List.of(
                        new EmblemaDTO(
                                "APRENDIZ_DE_TITULO", "Aprendiz de Título", "Concluiu a Fase 1.",
                                "🏅", 1, true, java.time.Instant.now()),
                        new EmblemaDTO(
                                "ESPECIALISTA_EM_INTRODUCAO", "Especialista em Introdução",
                                "Concluiu a Fase 2.", "📚", 2, false, null)),
                1,
                2,
                List.of());
        given(conquistasService.obterConquistas(aluno.getId())).willReturn(conquistas);

        mockMvc.perform(get("/api/gamificacao/conquistas").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.xpTotal").value(90))
                .andExpect(jsonPath("$.nivel.numero").value(2))
                .andExpect(jsonPath("$.nivel.nomeDoProximoNivel").value("Pesquisador"))
                .andExpect(jsonPath("$.nivel.percentualParaOProximo").value(15))
                .andExpect(jsonPath("$.niveis.length()").value(3))
                .andExpect(jsonPath("$.niveis[2].nome").value("Pesquisador"))
                .andExpect(jsonPath("$.niveis[2].xpMinimo").value(200))
                .andExpect(jsonPath("$.emblemasObtidos").value(1))
                .andExpect(jsonPath("$.totalDeEmblemas").value(2))
                .andExpect(jsonPath("$.emblemas[0].obtido").value(true))
                .andExpect(jsonPath("$.emblemas[1].obtido").value(false));
    }
}

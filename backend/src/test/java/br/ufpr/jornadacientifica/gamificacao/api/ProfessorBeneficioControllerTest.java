package br.ufpr.jornadacientifica.gamificacao.api;

import br.ufpr.jornadacientifica.gamificacao.aplicacao.BeneficioService;
import br.ufpr.jornadacientifica.gamificacao.aplicacao.UsoDeBeneficioService;
import br.ufpr.jornadacientifica.identidade.dominio.Papel;
import br.ufpr.jornadacientifica.identidade.dominio.Usuario;
import br.ufpr.jornadacientifica.identidade.infra.seguranca.JwtService;
import br.ufpr.jornadacientifica.identidade.infra.seguranca.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Cadastro de beneficios na fatia web (RF76): so professor entra, e o professorId sai do
 * token — nunca de um campo da requisicao.
 */
@WebMvcTest(ProfessorBeneficioController.class)
@Import({SecurityConfig.class, JwtService.class})
@TestPropertySource(properties = {
        "jornada.jwt.segredo=chave-de-teste-bem-longa-para-hmac-sha256-funcionar-direito",
        "jornada.jwt.expiracao-minutos=60"
})
class ProfessorBeneficioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private BeneficioService beneficioService;

    @MockitoBean
    private UsoDeBeneficioService usoDeBeneficioService;

    /** O criterio de teste da issue: aluno tentando marcar recebe 403. */
    @Test
    void alunoNaoMarcaUso() throws Exception {
        Usuario aluno = new Usuario("Aluno Um", "aluno1@ufpr.br", "hash", Papel.ALUNO);

        mockMvc.perform(post("/api/professor/beneficios/" + UUID.randomUUID() + "/concessoes/"
                        + UUID.randomUUID() + "/uso").header("Authorization", token(aluno)))
                .andExpect(status().isForbidden());
    }

    @Test
    void professorMarcaUsoComOIdDoToken() throws Exception {
        UUID beneficioId = UUID.randomUUID();
        UUID concessaoId = UUID.randomUUID();
        given(usoDeBeneficioService.marcarComoUtilizado(eq(beneficioId), eq(concessaoId), eq(professor.getId())))
                .willReturn(new ConcessaoDoBeneficioDTO(concessaoId, UUID.randomUUID(), "Aluno Um", "aluno1@ufpr.br",
                        Instant.now(), Instant.now(), true));

        mockMvc.perform(post("/api/professor/beneficios/" + beneficioId + "/concessoes/" + concessaoId + "/uso")
                        .header("Authorization", token(professor)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nomeDoAluno").value("Aluno Um"));
    }

    private final Usuario professor = new Usuario("Professora Ana", "ana@ufpr.br", "hash", Papel.PROFESSOR);

    private String token(Usuario usuario) {
        return "Bearer " + jwtService.gerarToken(usuario);
    }

    @Test
    void alunoRecebe403() throws Exception {
        Usuario aluno = new Usuario("Aluno Um", "aluno1@ufpr.br", "hash", Papel.ALUNO);

        mockMvc.perform(get("/api/professor/beneficios").header("Authorization", token(aluno)))
                .andExpect(status().isForbidden());
    }

    @Test
    void semTokenRecebe401() throws Exception {
        mockMvc.perform(get("/api/professor/beneficios"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void listaOsBeneficiosDoProfessorDoToken() throws Exception {
        UUID faseId = UUID.randomUUID();
        given(beneficioService.listarDoProfessor(eq(professor.getId()))).willReturn(List.of(
                new BeneficioDTO(UUID.randomUUID(), faseId, "Ponto extra", "Meio ponto.", null, true, Instant.now(), 0L, false)));

        mockMvc.perform(get("/api/professor/beneficios").header("Authorization", token(professor)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].titulo").value("Ponto extra"))
                .andExpect(jsonPath("$[0].ativo").value(true));
    }

    @Test
    void criaComOProfessorDoToken() throws Exception {
        UUID faseId = UUID.randomUUID();
        given(beneficioService.criar(eq(professor.getId()), eq(faseId), eq("Ponto extra"), eq("Meio ponto.")))
                .willReturn(new BeneficioDTO(UUID.randomUUID(), faseId, "Ponto extra", "Meio ponto.", null, true, Instant.now(), 0L, false));

        mockMvc.perform(post("/api/professor/beneficios")
                        .header("Authorization", token(professor))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"faseId\":\"" + faseId + "\",\"titulo\":\"Ponto extra\",\"descricao\":\"Meio ponto.\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.faseId").value(faseId.toString()));
    }

    @Test
    void recusaCadastroSemTitulo() throws Exception {
        mockMvc.perform(post("/api/professor/beneficios")
                        .header("Authorization", token(professor))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"faseId\":\"" + UUID.randomUUID() + "\",\"titulo\":\"\",\"descricao\":\"Meio ponto.\"}"))
                .andExpect(status().isBadRequest());
    }

    /** Regra 6: o servico recusa o beneficio de outro professor, e a API responde 403. */
    @Test
    void professorNaoEditaBeneficioDeOutro() throws Exception {
        UUID beneficioId = UUID.randomUUID();
        UUID faseId = UUID.randomUUID();
        given(beneficioService.editar(eq(beneficioId), eq(professor.getId()), eq(faseId), eq("X"), eq("Y")))
                .willThrow(new AccessDeniedException("Este beneficio e de outro professor."));

        mockMvc.perform(put("/api/professor/beneficios/" + beneficioId)
                        .header("Authorization", token(professor))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"faseId\":\"" + faseId + "\",\"titulo\":\"X\",\"descricao\":\"Y\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void professorLigaOResgatePeloWhatsapp() throws Exception {
        UUID beneficioId = UUID.randomUUID();
        given(beneficioService.ligarResgatePorWhatsapp(eq(beneficioId), eq(professor.getId())))
                .willReturn(new BeneficioDTO(beneficioId, UUID.randomUUID(), "Ponto extra", "Meio ponto.", null, true,
                        Instant.now(), 0L, true));

        mockMvc.perform(post("/api/professor/beneficios/" + beneficioId + "/resgate-por-whatsapp")
                        .header("Authorization", token(professor)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resgatePorWhatsapp").value(true));
    }
}

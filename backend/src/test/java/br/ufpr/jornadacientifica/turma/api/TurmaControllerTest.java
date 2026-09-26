package br.ufpr.jornadacientifica.turma.api;

import br.ufpr.jornadacientifica.identidade.dominio.Papel;
import br.ufpr.jornadacientifica.identidade.dominio.Usuario;
import br.ufpr.jornadacientifica.identidade.infra.seguranca.JwtService;
import br.ufpr.jornadacientifica.identidade.infra.seguranca.SecurityConfig;
import br.ufpr.jornadacientifica.turma.aplicacao.MatriculaService;
import br.ufpr.jornadacientifica.turma.aplicacao.TurmaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * A gestao de turmas na fatia web: aluno nao entra, e o professorId usado na consulta
 * sai do token — nunca de um campo da requisicao, senao um professor criaria turma no
 * nome de outro.
 */
@WebMvcTest(TurmaController.class)
@Import({SecurityConfig.class, JwtService.class})
@TestPropertySource(properties = {
        "jornada.jwt.segredo=chave-de-teste-bem-longa-para-hmac-sha256-funcionar-direito",
        "jornada.jwt.expiracao-minutos=60"
})
class TurmaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private TurmaService turmaService;

    @MockitoBean
    private MatriculaService matriculaService;

    @Test
    void deveResponderQuatroZeroUmSemToken() throws Exception {
        mockMvc.perform(get("/api/professor/turmas"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void deveRecusarAlunoNaGestaoDeTurmas() throws Exception {
        Usuario aluno = new Usuario("Aluno Um", "aluno1@ufpr.br", "hash", Papel.ALUNO);
        String token = jwtService.gerarToken(aluno);

        mockMvc.perform(get("/api/professor/turmas").header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void deveListarAsTurmasDoProfessorAutenticado() throws Exception {
        Usuario professor = new Usuario("Professora Ana", "ana@ufpr.br", "hash", Papel.PROFESSOR);
        String token = jwtService.gerarToken(professor);
        given(turmaService.listarDoProfessor(eq(professor.getId()))).willReturn(List.of(
                new TurmaDTO(UUID.randomUUID(), "Metodologia", "TADS-MC-2026-1", "2026/1", 3, Instant.now())));

        mockMvc.perform(get("/api/professor/turmas").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].codigo").value("TADS-MC-2026-1"))
                .andExpect(jsonPath("$[0].quantidadeDeAlunos").value(3));
    }

    @Test
    void deveCriarTurmaParaOProfessorDoToken() throws Exception {
        Usuario professor = new Usuario("Professora Ana", "ana@ufpr.br", "hash", Papel.PROFESSOR);
        String token = jwtService.gerarToken(professor);
        given(turmaService.criar(eq(professor.getId()), eq("Metodologia"), eq("TADS-MC-2026-1"), eq("2026/1")))
                .willReturn(new TurmaDTO(
                        UUID.randomUUID(), "Metodologia", "TADS-MC-2026-1", "2026/1", 0, Instant.now()));

        mockMvc.perform(post("/api/professor/turmas")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Metodologia\",\"codigo\":\"TADS-MC-2026-1\",\"periodo\":\"2026/1\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.codigo").value("TADS-MC-2026-1"));
    }

    @Test
    void deveRecusarTurmaSemCodigo() throws Exception {
        Usuario professor = new Usuario("Professora Ana", "ana@ufpr.br", "hash", Papel.PROFESSOR);
        String token = jwtService.gerarToken(professor);

        mockMvc.perform(post("/api/professor/turmas")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Metodologia\",\"codigo\":\"\",\"periodo\":\"2026/1\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deveMatricularPeloIdDoAluno() throws Exception {
        Usuario professor = new Usuario("Professora Ana", "ana@ufpr.br", "hash", Papel.PROFESSOR);
        String token = jwtService.gerarToken(professor);
        UUID turmaId = UUID.randomUUID();
        UUID alunoId = UUID.randomUUID();
        given(matriculaService.matricular(eq(turmaId), eq(professor.getId()), eq(alunoId)))
                .willReturn(new MatriculaDTO(
                        UUID.randomUUID(), turmaId, alunoId, "Aluno Um", "aluno1@ufpr.br", "ATIVA", Instant.now()));

        mockMvc.perform(post("/api/professor/turmas/" + turmaId + "/matriculas")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"alunoId\":\"" + alunoId + "\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("ATIVA"));
    }

    @Test
    void deveRecusarMatriculaSemAlunoId() throws Exception {
        Usuario professor = new Usuario("Professora Ana", "ana@ufpr.br", "hash", Papel.PROFESSOR);
        String token = jwtService.gerarToken(professor);

        mockMvc.perform(post("/api/professor/turmas/" + UUID.randomUUID() + "/matriculas")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    // --- alunos sem turma (RF75) -------------------------------------------

    @Test
    void deveListarAlunosSemTurmaParaOProfessor() throws Exception {
        Usuario professor = new Usuario("Professora Ana", "ana@ufpr.br", "hash", Papel.PROFESSOR);
        String token = jwtService.gerarToken(professor);
        given(matriculaService.listarAlunosSemTurma()).willReturn(List.of(
                new AlunoSemTurmaDTO(UUID.randomUUID(), "Aluno Novo", "novo@ufpr.br")));

        mockMvc.perform(get("/api/professor/turmas/alunos-sem-turma").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nomeCompleto").value("Aluno Novo"))
                .andExpect(jsonPath("$[0].emailInstitucional").value("novo@ufpr.br"));
    }

    @Test
    void deveRecusarAlunoNaListaDeAlunosSemTurma() throws Exception {
        Usuario aluno = new Usuario("Aluno Um", "aluno1@ufpr.br", "hash", Papel.ALUNO);
        String token = jwtService.gerarToken(aluno);

        mockMvc.perform(get("/api/professor/turmas/alunos-sem-turma").header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void deveResponderQuatroZeroUmNaListaDeAlunosSemTurmaSemToken() throws Exception {
        mockMvc.perform(get("/api/professor/turmas/alunos-sem-turma"))
                .andExpect(status().isUnauthorized());
    }
}

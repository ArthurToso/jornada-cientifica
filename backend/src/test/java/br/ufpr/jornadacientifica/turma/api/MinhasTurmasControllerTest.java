package br.ufpr.jornadacientifica.turma.api;

import br.ufpr.jornadacientifica.identidade.dominio.Papel;
import br.ufpr.jornadacientifica.identidade.dominio.Usuario;
import br.ufpr.jornadacientifica.identidade.infra.seguranca.JwtService;
import br.ufpr.jornadacientifica.identidade.infra.seguranca.SecurityConfig;
import br.ufpr.jornadacientifica.turma.aplicacao.TurmaService;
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

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * A lista de turmas do aluno. O alunoId vem do token: nao ha rota que aceite um id de
 * aluno por parametro, entao um aluno nao consegue pedir a turma de outro.
 */
@WebMvcTest(MinhasTurmasController.class)
@Import({SecurityConfig.class, JwtService.class})
@TestPropertySource(properties = {
        "jornada.jwt.segredo=chave-de-teste-bem-longa-para-hmac-sha256-funcionar-direito",
        "jornada.jwt.expiracao-minutos=60"
})
class MinhasTurmasControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private TurmaService turmaService;

    @Test
    void deveResponderQuatroZeroUmSemToken() throws Exception {
        mockMvc.perform(get("/api/aluno/turmas"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void deveRecusarProfessorNaListaDoAluno() throws Exception {
        Usuario professor = new Usuario("Professora Ana", "ana@ufpr.br", "hash", Papel.PROFESSOR);
        String token = jwtService.gerarToken(professor);

        mockMvc.perform(get("/api/aluno/turmas").header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void deveListarATurmaDoAlunoAutenticadoComONomeDoProfessor() throws Exception {
        Usuario aluno = new Usuario("Aluno Um", "aluno1@ufpr.br", "hash", Papel.ALUNO);
        String token = jwtService.gerarToken(aluno);
        given(turmaService.listarDoAluno(eq(aluno.getId()))).willReturn(List.of(
                new TurmaDoAlunoDTO(
                        UUID.randomUUID(), "Metodologia", "TADS-MC-2026-1", "2026/1", "Professora Ana", Instant.now())));

        mockMvc.perform(get("/api/aluno/turmas").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].codigo").value("TADS-MC-2026-1"))
                .andExpect(jsonPath("$[0].nomeDoProfessor").value("Professora Ana"));
    }

    /** Aluno sem turma: lista vazia, e nao erro. O 409 mora em /api/jornada. */
    @Test
    void alunoSemTurmaRecebeListaVazia() throws Exception {
        Usuario aluno = new Usuario("Aluno Novo", "novo@ufpr.br", "hash", Papel.ALUNO);
        String token = jwtService.gerarToken(aluno);
        given(turmaService.listarDoAluno(eq(aluno.getId()))).willReturn(List.of());

        mockMvc.perform(get("/api/aluno/turmas").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }
}

package br.ufpr.jornadacientifica.gamificacao.api;

import br.ufpr.jornadacientifica.comum.excecao.RecursoNaoEncontradoException;
import br.ufpr.jornadacientifica.gamificacao.aplicacao.FraseDaJornadaService;
import br.ufpr.jornadacientifica.identidade.dominio.Papel;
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

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Frase da jornada na fatia web (RF89): cada papel so entra nas proprias rotas (regra 6)
 * e o aluno usado na consulta e o do token.
 */
@WebMvcTest(FraseDaJornadaController.class)
@Import({SecurityConfig.class, JwtService.class})
@TestPropertySource(properties = {
        "jornada.jwt.segredo=chave-de-teste-bem-longa-para-hmac-sha256-funcionar-direito",
        "jornada.jwt.expiracao-minutos=60"
})
class FraseDaJornadaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private FraseDaJornadaService fraseDaJornadaService;

    private String tokenDeAluno(Usuario aluno) {
        return "Bearer " + jwtService.gerarToken(aluno);
    }

    private String tokenDeProfessor() {
        Usuario professor = new Usuario("Professora Ana", "ana@ufpr.br", "hash", Papel.PROFESSOR);
        return "Bearer " + jwtService.gerarToken(professor);
    }

    // --- aluno -----------------------------------------------------------------

    @Test
    void alunoRecebeAFraseDoProprioToken() throws Exception {
        Usuario aluno = new Usuario("Aluno Um", "aluno1@ufpr.br", "hash", Papel.ALUNO);
        given(fraseDaJornadaService.obterDoAluno(aluno.getId())).willReturn(List.of(
                new PosicaoDaFraseDTO(UUID.randomUUID(), 1, true, "Grandes"),
                new PosicaoDaFraseDTO(UUID.randomUUID(), 2, false, null)));

        mockMvc.perform(get("/api/gamificacao/frase").header("Authorization", tokenDeAluno(aluno)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].texto").value("Grandes"))
                .andExpect(jsonPath("$[0].conquistada").value(true))
                .andExpect(jsonPath("$[1].conquistada").value(false))
                .andExpect(jsonPath("$[1].texto").doesNotExist());
    }

    @Test
    void professorNaoUsaARotaDoAluno() throws Exception {
        mockMvc.perform(get("/api/gamificacao/frase").header("Authorization", tokenDeProfessor()))
                .andExpect(status().isForbidden());
    }

    @Test
    void semTokenE401() throws Exception {
        mockMvc.perform(get("/api/gamificacao/frase"))
                .andExpect(status().isUnauthorized());
    }

    // --- professor -------------------------------------------------------------

    @Test
    void professorListaAsFasesComOsTrechos() throws Exception {
        given(fraseDaJornadaService.listarParaProfessor()).willReturn(List.of(
                new TrechoDaFraseDTO(UUID.randomUUID(), 1, "Aprendiz de Título", "Grandes")));

        mockMvc.perform(get("/api/professor/frase").header("Authorization", tokenDeProfessor()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].faseNome").value("Aprendiz de Título"))
                .andExpect(jsonPath("$[0].texto").value("Grandes"));
    }

    @Test
    void professorSalvaOTrechoDaFase() throws Exception {
        UUID faseId = UUID.randomUUID();
        given(fraseDaJornadaService.salvar(eq(faseId), eq("ideias")))
                .willReturn(new TrechoDaFraseDTO(faseId, 2, "Especialista", "ideias"));

        mockMvc.perform(put("/api/professor/frase/fases/" + faseId)
                        .header("Authorization", tokenDeProfessor())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"texto\":\"ideias\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.texto").value("ideias"));
    }

    @Test
    void trechoComMaisDeQuarentaCaracteresE400() throws Exception {
        String quarentaEUm = "a".repeat(41);

        mockMvc.perform(put("/api/professor/frase/fases/" + UUID.randomUUID())
                        .header("Authorization", tokenDeProfessor())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"texto\":\"" + quarentaEUm + "\"}"))
                .andExpect(status().isBadRequest());
        verify(fraseDaJornadaService, never()).salvar(any(), any());
    }

    @Test
    void trechoEmBrancoE400() throws Exception {
        mockMvc.perform(put("/api/professor/frase/fases/" + UUID.randomUUID())
                        .header("Authorization", tokenDeProfessor())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"texto\":\"   \"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void faseInexistenteE404() throws Exception {
        UUID faseId = UUID.randomUUID();
        given(fraseDaJornadaService.salvar(eq(faseId), any()))
                .willThrow(new RecursoNaoEncontradoException("Fase nao encontrada."));

        mockMvc.perform(put("/api/professor/frase/fases/" + faseId)
                        .header("Authorization", tokenDeProfessor())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"texto\":\"ideias\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void professorRemoveOTrecho() throws Exception {
        UUID faseId = UUID.randomUUID();

        mockMvc.perform(delete("/api/professor/frase/fases/" + faseId).header("Authorization", tokenDeProfessor()))
                .andExpect(status().isNoContent());
        verify(fraseDaJornadaService).remover(faseId);
    }

    @Test
    void alunoNaoCadastraTrecho() throws Exception {
        Usuario aluno = new Usuario("Aluno Um", "aluno1@ufpr.br", "hash", Papel.ALUNO);

        mockMvc.perform(put("/api/professor/frase/fases/" + UUID.randomUUID())
                        .header("Authorization", tokenDeAluno(aluno))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"texto\":\"ideias\"}"))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/professor/frase").header("Authorization", tokenDeAluno(aluno)))
                .andExpect(status().isForbidden());
        verify(fraseDaJornadaService, never()).salvar(any(), any());
    }
}

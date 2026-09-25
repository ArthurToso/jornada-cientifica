package br.ufpr.jornadacientifica.jornada.api;

import br.ufpr.jornadacientifica.identidade.dominio.Papel;
import br.ufpr.jornadacientifica.identidade.dominio.Usuario;
import br.ufpr.jornadacientifica.identidade.infra.seguranca.JwtService;
import br.ufpr.jornadacientifica.identidade.infra.seguranca.SecurityConfig;
import br.ufpr.jornadacientifica.jornada.aplicacao.TrilhaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Cobre a trilha do aluno na fatia web: so aluno entra (regra 6), o alunoId e o do
 * token, e cada fase leva as etapas com nome e estado para o card do dashboard.
 */
@WebMvcTest(JornadaController.class)
@Import({SecurityConfig.class, JwtService.class})
@TestPropertySource(properties = {
        "jornada.jwt.segredo=chave-de-teste-bem-longa-para-hmac-sha256-funcionar-direito",
        "jornada.jwt.expiracao-minutos=60"
})
class JornadaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private TrilhaService trilhaService;

    @Test
    void deveRecusarProfessorNaTrilhaDoAluno() throws Exception {
        Usuario professor = new Usuario("Professora Ana", "ana@ufpr.br", "hash", Papel.PROFESSOR);
        String token = jwtService.gerarToken(professor);

        mockMvc.perform(get("/api/jornada").header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void deveDevolverAsEtapasDeCadaFaseComNomeEEstado() throws Exception {
        Usuario aluno = new Usuario("Aluno Um", "aluno1@ufpr.br", "hash", Papel.ALUNO);
        String token = jwtService.gerarToken(aluno);

        UUID faseId = UUID.randomUUID();
        FaseNaTrilhaDTO fase = new FaseNaTrilhaDTO(
                faseId, 2, "Especialista em Introdução", "Descrição.", 120, 200,
                true, "EM_ANDAMENTO", 2, 1,
                List.of(
                        new EtapaNaTrilhaDTO(UUID.randomUUID(), 1, "Artigos relacionados", "APROVADA"),
                        new EtapaNaTrilhaDTO(UUID.randomUUID(), 2, "Introdução", "REVISAO_NECESSARIA")));
        FaseNaTrilhaDTO bloqueada = new FaseNaTrilhaDTO(
                UUID.randomUUID(), 3, "Arquiteto de Metodologia", "Descrição.", 60, 100,
                false, "NAO_INICIADA", 1, 0, List.of());
        given(trilhaService.obterTrilha(aluno.getId()))
                .willReturn(new TrilhaDTO(UUID.randomUUID(), faseId, List.of(fase, bloqueada)));

        mockMvc.perform(get("/api/jornada").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fases[0].etapas[0].nome").value("Artigos relacionados"))
                .andExpect(jsonPath("$.fases[0].etapas[1].estado").value("REVISAO_NECESSARIA"))
                .andExpect(jsonPath("$.fases[1].etapas").isEmpty());
    }
}

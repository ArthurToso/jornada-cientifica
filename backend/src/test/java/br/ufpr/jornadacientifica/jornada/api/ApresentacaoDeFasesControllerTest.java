package br.ufpr.jornadacientifica.jornada.api;

import br.ufpr.jornadacientifica.identidade.infra.seguranca.JwtService;
import br.ufpr.jornadacientifica.identidade.infra.seguranca.SecurityConfig;
import br.ufpr.jornadacientifica.jornada.aplicacao.CatalogoDeFasesService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * A apresentacao das fases e o unico endpoint do modulo jornada aberto sem login.
 * O teste importa o SecurityConfig de verdade para provar as duas metades da regra:
 * o GET passa sem token, e qualquer outro metodo na mesma rota continua fechado.
 */
@WebMvcTest(ApresentacaoDeFasesController.class)
@Import({SecurityConfig.class, JwtService.class})
@TestPropertySource(properties = {
        "jornada.jwt.segredo=chave-de-teste-bem-longa-para-hmac-sha256-funcionar-direito",
        "jornada.jwt.expiracao-minutos=60"
})
class ApresentacaoDeFasesControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CatalogoDeFasesService catalogoDeFasesService;

    @Test
    void deveApresentarAsFasesSemToken() throws Exception {
        given(catalogoDeFasesService.listarParaApresentacao()).willReturn(List.of(
                new FaseApresentadaDTO(1, "Aprendiz de Título", List.of("Título")),
                new FaseApresentadaDTO(2, "Especialista em Introdução e Fundamentação Teórica",
                        List.of("Artigos de Referência", "Introdução", "Fundamentação Teórica"))));

        mockMvc.perform(get("/api/fases/apresentacao"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].ordem").value(1))
                .andExpect(jsonPath("$[0].nome").value("Aprendiz de Título"))
                .andExpect(jsonPath("$[1].etapas[2]").value("Fundamentação Teórica"))
                .andExpect(jsonPath("$[1].id").doesNotExist());
    }

    @Test
    void outroMetodoNaMesmaRotaContinuaExigindoLogin() throws Exception {
        mockMvc.perform(post("/api/fases/apresentacao"))
                .andExpect(status().isUnauthorized());
    }
}

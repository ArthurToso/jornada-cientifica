package br.ufpr.jornadacientifica.gamificacao.api;

import br.ufpr.jornadacientifica.comum.excecao.RecursoNaoEncontradoException;
import br.ufpr.jornadacientifica.gamificacao.aplicacao.CatalogoDeEmblemasService;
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

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** RF90 na fatia web: o nome da medalha de cada fase, so para professor. */
@WebMvcTest(ProfessorEmblemaController.class)
@Import({SecurityConfig.class, JwtService.class})
@TestPropertySource(properties = {
        "jornada.jwt.segredo=chave-de-teste-bem-longa-para-hmac-sha256-funcionar-direito",
        "jornada.jwt.expiracao-minutos=60"
})
class ProfessorEmblemaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private CatalogoDeEmblemasService catalogoDeEmblemasService;

    private String token(Papel papel) {
        Usuario usuario = new Usuario("Pessoa", "pessoa@ufpr.br", "hash", papel);
        return "Bearer " + jwtService.gerarToken(usuario);
    }

    @Test
    void professorListaAsMedalhas() throws Exception {
        given(catalogoDeEmblemasService.listar())
                .willReturn(List.of(new EmblemaDoCatalogoDTO(1, "Aprendiz de Título")));

        mockMvc.perform(get("/api/professor/emblemas").header("Authorization", token(Papel.PROFESSOR)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].faseOrdem").value(1))
                .andExpect(jsonPath("$[0].nome").value("Aprendiz de Título"));
    }

    @Test
    void professorRenomeiaAMedalha() throws Exception {
        given(catalogoDeEmblemasService.renomear(1, "Primeiro título"))
                .willReturn(new EmblemaDoCatalogoDTO(1, "Primeiro título"));

        mockMvc.perform(put("/api/professor/emblemas/fase/1")
                        .header("Authorization", token(Papel.PROFESSOR))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Primeiro título\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Primeiro título"));
    }

    @Test
    void alunoNaoVeNemRenomeia() throws Exception {
        mockMvc.perform(get("/api/professor/emblemas").header("Authorization", token(Papel.ALUNO)))
                .andExpect(status().isForbidden());
        mockMvc.perform(put("/api/professor/emblemas/fase/1")
                        .header("Authorization", token(Papel.ALUNO))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Outro\"}"))
                .andExpect(status().isForbidden());

        verify(catalogoDeEmblemasService, never()).renomear(anyInt(), anyString());
    }

    @Test
    void nomeEmBrancoDa400() throws Exception {
        mockMvc.perform(put("/api/professor/emblemas/fase/1")
                        .header("Authorization", token(Papel.PROFESSOR))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\" \"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void faseSemMedalhaDa404() throws Exception {
        given(catalogoDeEmblemasService.renomear(9, "Nome"))
                .willThrow(new RecursoNaoEncontradoException("Nenhuma medalha para a fase 9."));

        mockMvc.perform(put("/api/professor/emblemas/fase/9")
                        .header("Authorization", token(Papel.PROFESSOR))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Nome\"}"))
                .andExpect(status().isNotFound());
    }
}

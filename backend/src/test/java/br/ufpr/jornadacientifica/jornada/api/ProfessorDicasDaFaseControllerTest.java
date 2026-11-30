package br.ufpr.jornadacientifica.jornada.api;

import br.ufpr.jornadacientifica.arquivo.ArquivoFacade;
import br.ufpr.jornadacientifica.comum.excecao.RecursoNaoEncontradoException;
import br.ufpr.jornadacientifica.identidade.dominio.Papel;
import br.ufpr.jornadacientifica.identidade.dominio.Usuario;
import br.ufpr.jornadacientifica.identidade.infra.seguranca.JwtService;
import br.ufpr.jornadacientifica.identidade.infra.seguranca.SecurityConfig;
import br.ufpr.jornadacientifica.jornada.aplicacao.CatalogoDeFasesService;
import br.ufpr.jornadacientifica.jornada.aplicacao.OrientacaoService;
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
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** JC0134 na fatia web: PUT /api/professor/fases/{faseId}/dicas. So professor escreve. */
@WebMvcTest(ProfessorOrientacaoController.class)
@Import({SecurityConfig.class, JwtService.class})
@TestPropertySource(properties = {
        "jornada.jwt.segredo=chave-de-teste-bem-longa-para-hmac-sha256-funcionar-direito",
        "jornada.jwt.expiracao-minutos=60"
})
class ProfessorDicasDaFaseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private CatalogoDeFasesService catalogoDeFasesService;

    @MockitoBean
    private OrientacaoService orientacaoService;

    @MockitoBean
    private ArquivoFacade arquivoFacade;

    private final UUID faseId = UUID.randomUUID();
    private final UUID etapaId = UUID.randomUUID();

    private String token(Papel papel) {
        Usuario usuario = new Usuario("Pessoa", "pessoa@ufpr.br", "hash", papel);
        return "Bearer " + jwtService.gerarToken(usuario);
    }

    private FaseParaProfessorDTO faseComDicas(String dicas) {
        return new FaseParaProfessorDTO(faseId, 3, "Arquiteto de Metodologia", "Descrição.", 120, 150, 1,
                null, List.of(), null, List.of(new EtapaDoCatalogoDTO(etapaId, 1, "Metodologia", dicas)));
    }

    private String corpo(String dicas) {
        return "{\"etapas\":[{\"etapaId\":\"" + etapaId + "\",\"dicas\":\"" + dicas + "\"}]}";
    }

    @Test
    void professorEscreveAsDicasEFaseVoltaComElas() throws Exception {
        given(catalogoDeFasesService.alterarDicas(eq(faseId), anyList()))
                .willReturn(faseComDicas("Descreva o método passo a passo."));

        mockMvc.perform(put("/api/professor/fases/{faseId}/dicas", faseId)
                        .header("Authorization", token(Papel.PROFESSOR))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo("Descreva o método passo a passo.")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.etapas[0].dicas").value("Descreva o método passo a passo."));
    }

    @Test
    void dicasEmBrancoPassamPelaValidacao() throws Exception {
        given(catalogoDeFasesService.alterarDicas(eq(faseId), anyList())).willReturn(faseComDicas(null));

        mockMvc.perform(put("/api/professor/fases/{faseId}/dicas", faseId)
                        .header("Authorization", token(Papel.PROFESSOR))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo("")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.etapas[0].dicas").doesNotExist());
    }

    @Test
    void alunoNaoEscreveDicas() throws Exception {
        mockMvc.perform(put("/api/professor/fases/{faseId}/dicas", faseId)
                        .header("Authorization", token(Papel.ALUNO))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo("Dica.")))
                .andExpect(status().isForbidden());

        verify(catalogoDeFasesService, never()).alterarDicas(any(), anyList());
    }

    @Test
    void dicasComMaisDe2000CaracteresDao400() throws Exception {
        mockMvc.perform(put("/api/professor/fases/{faseId}/dicas", faseId)
                        .header("Authorization", token(Papel.PROFESSOR))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo("a".repeat(2001))))
                .andExpect(status().isBadRequest());

        verify(catalogoDeFasesService, never()).alterarDicas(any(), anyList());
    }

    @Test
    void faseInexistenteDa404() throws Exception {
        given(catalogoDeFasesService.alterarDicas(eq(faseId), anyList()))
                .willThrow(new RecursoNaoEncontradoException("Fase nao encontrada."));

        mockMvc.perform(put("/api/professor/fases/{faseId}/dicas", faseId)
                        .header("Authorization", token(Papel.PROFESSOR))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo("Dica.")))
                .andExpect(status().isNotFound());
    }
}

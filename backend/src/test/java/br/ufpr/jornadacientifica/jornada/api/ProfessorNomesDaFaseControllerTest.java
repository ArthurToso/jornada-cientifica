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
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** RF90 na fatia web: PUT /api/professor/fases/{faseId}/nomes. So professor renomeia. */
@WebMvcTest(ProfessorOrientacaoController.class)
@Import({SecurityConfig.class, JwtService.class})
@TestPropertySource(properties = {
        "jornada.jwt.segredo=chave-de-teste-bem-longa-para-hmac-sha256-funcionar-direito",
        "jornada.jwt.expiracao-minutos=60"
})
class ProfessorNomesDaFaseControllerTest {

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

    private FaseParaProfessorDTO faseRenomeada() {
        return new FaseParaProfessorDTO(faseId, 2, "Leitura e Introdução", "Descrição.", 180, 120, 1,
                null, List.of(), null, List.of(new EtapaDoCatalogoDTO(etapaId, 1, "Abertura", null)));
    }

    private String corpo(String nomeFase, String nomeEtapa) {
        return "{\"nome\":\"" + nomeFase + "\",\"etapas\":[{\"etapaId\":\"" + etapaId + "\",\"nome\":\"" + nomeEtapa + "\"}]}";
    }

    @Test
    void professorRenomeiaEFaseVoltaComOsNomesNovos() throws Exception {
        given(catalogoDeFasesService.renomear(eq(faseId), eq("Leitura e Introdução"), anyList()))
                .willReturn(faseRenomeada());

        mockMvc.perform(put("/api/professor/fases/{faseId}/nomes", faseId)
                        .header("Authorization", token(Papel.PROFESSOR))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo("Leitura e Introdução", "Abertura")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Leitura e Introdução"))
                .andExpect(jsonPath("$.etapas[0].nome").value("Abertura"));
    }

    @Test
    void alunoNaoRenomeia() throws Exception {
        mockMvc.perform(put("/api/professor/fases/{faseId}/nomes", faseId)
                        .header("Authorization", token(Papel.ALUNO))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo("Outro", "Outra")))
                .andExpect(status().isForbidden());

        verify(catalogoDeFasesService, never()).renomear(any(), anyString(), anyList());
    }

    @Test
    void nomeDaFaseEmBrancoDa400() throws Exception {
        mockMvc.perform(put("/api/professor/fases/{faseId}/nomes", faseId)
                        .header("Authorization", token(Papel.PROFESSOR))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo("  ", "Abertura")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void nomeDeEtapaComMaisDe150Da400() throws Exception {
        mockMvc.perform(put("/api/professor/fases/{faseId}/nomes", faseId)
                        .header("Authorization", token(Papel.PROFESSOR))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo("Fase", "a".repeat(151))))
                .andExpect(status().isBadRequest());

        verify(catalogoDeFasesService, never()).renomear(any(), anyString(), anyList());
    }

    @Test
    void faseInexistenteDa404() throws Exception {
        given(catalogoDeFasesService.renomear(eq(faseId), anyString(), anyList()))
                .willThrow(new RecursoNaoEncontradoException("Fase nao encontrada."));

        mockMvc.perform(put("/api/professor/fases/{faseId}/nomes", faseId)
                        .header("Authorization", token(Papel.PROFESSOR))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo("Fase", "Etapa")))
                .andExpect(status().isNotFound());
    }
}

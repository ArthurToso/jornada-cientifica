package br.ufpr.jornadacientifica.artigo.api;

import br.ufpr.jornadacientifica.artigo.aplicacao.ArtigoPreviewService;
import br.ufpr.jornadacientifica.artigo.aplicacao.EdicaoFinalService;
import br.ufpr.jornadacientifica.artigo.aplicacao.ExportacaoArtigoService;
import br.ufpr.jornadacientifica.artigo.aplicacao.FiguraService;
import br.ufpr.jornadacientifica.artigo.aplicacao.ReferenciaBibliograficaService;
import br.ufpr.jornadacientifica.artigo.aplicacao.SecaoObrigatoriaAusenteException;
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

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Fatia web do rascunho da edicao final (RF86): so aluno entra (regra 6), o aluno
 * consultado e o do token, e secao de origem faltando vira 409 com codigo.
 */
@WebMvcTest(ArtigoController.class)
@Import({SecurityConfig.class, JwtService.class})
@TestPropertySource(properties = {
        "jornada.jwt.segredo=chave-de-teste-bem-longa-para-hmac-sha256-funcionar-direito",
        "jornada.jwt.expiracao-minutos=60"
})
class ArtigoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private ExportacaoArtigoService exportacaoArtigoService;

    @MockitoBean
    private ReferenciaBibliograficaService referenciaService;

    @MockitoBean
    private FiguraService figuraService;

    @MockitoBean
    private ArtigoPreviewService artigoPreviewService;

    @MockitoBean
    private EdicaoFinalService edicaoFinalService;

    @Test
    void professorNaoAbreAEdicaoFinal() throws Exception {
        Usuario professor = new Usuario("Professora Ana", "ana@ufpr.br", "hash", Papel.PROFESSOR);

        mockMvc.perform(get("/api/artigo/edicao-final")
                        .header("Authorization", "Bearer " + jwtService.gerarToken(professor)))
                .andExpect(status().isForbidden());
    }

    @Test
    void alunoRecebeORascunhoDaPropriaJornada() throws Exception {
        Usuario aluno = new Usuario("Aluno Um", "aluno1@ufpr.br", "hash", Papel.ALUNO);
        UUID etapaId = UUID.randomUUID();
        UUID origemId = UUID.randomUUID();
        SecaoEdicaoFinalDTO titulo = new SecaoEdicaoFinalDTO(
                "titulo", "Título do Artigo", origemId, "TEXTO_CURTO", "Titulo ajustado",
                "TEXTO_CURTO", "Titulo da Fase 1", 10, 200);
        given(edicaoFinalService.montarRascunho(aluno.getId()))
                .willReturn(new EdicaoFinalDTO(etapaId, 2, List.of(titulo)));

        mockMvc.perform(get("/api/artigo/edicao-final")
                        .header("Authorization", "Bearer " + jwtService.gerarToken(aluno)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.etapaId").value(etapaId.toString()))
                .andExpect(jsonPath("$.ultimaVersao").value(2))
                .andExpect(jsonPath("$.secoes[0].chave").value("titulo"))
                .andExpect(jsonPath("$.secoes[0].conteudo").value("Titulo ajustado"))
                .andExpect(jsonPath("$.secoes[0].conteudoDeOrigem").value("Titulo da Fase 1"))
                .andExpect(jsonPath("$.secoes[0].tamanhoMaximo").value(200));
    }

    @Test
    void secaoDeOrigemFaltandoViraConflitoComCodigo() throws Exception {
        Usuario aluno = new Usuario("Aluno Um", "aluno1@ufpr.br", "hash", Papel.ALUNO);
        given(edicaoFinalService.montarRascunho(aluno.getId()))
                .willThrow(new SecaoObrigatoriaAusenteException(
                        "Envie a etapa Metodologia antes de montar o artigo final."));

        mockMvc.perform(get("/api/artigo/edicao-final")
                        .header("Authorization", "Bearer " + jwtService.gerarToken(aluno)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("SECAO_OBRIGATORIA_AUSENTE"));
    }
}

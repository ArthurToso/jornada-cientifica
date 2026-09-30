package br.ufpr.jornadacientifica.biblioteca.api;

import br.ufpr.jornadacientifica.arquivo.api.ArquivoDTO;
import br.ufpr.jornadacientifica.arquivo.ArquivoFacade;
import br.ufpr.jornadacientifica.biblioteca.aplicacao.MaterialService;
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

import java.time.Instant;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BibliotecaController.class)
@Import({SecurityConfig.class, JwtService.class})
@TestPropertySource(properties = {
        "jornada.jwt.segredo=chave-de-teste-bem-longa-para-hmac-sha256-funcionar-direito",
        "jornada.jwt.expiracao-minutos=60"
})
class BibliotecaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private MaterialService materialService;

    @MockitoBean
    private ArquivoFacade arquivoFacade;

    private final Usuario professor = new Usuario("Professora Ana", "ana@ufpr.br", "hash", Papel.PROFESSOR);

    @Test
    void alunoNaoPublicaMaterial() throws Exception {
        Usuario aluno = new Usuario("Aluno Um", "aluno1@ufpr.br", "hash", Papel.ALUNO);

        mockMvc.perform(multipart("/api/biblioteca/materiais")
                        .file("arquivo", new byte[] {1})
                        .param("titulo", "Guia")
                        .param("descricao", "Leitura")
                        .header("Authorization", token(aluno)))
                .andExpect(status().isForbidden());
    }

    @Test
    void professorPublicaComOIdDoToken() throws Exception {
        UUID faseId = UUID.randomUUID();
        UUID materialId = UUID.randomUUID();
        UUID arquivoId = UUID.randomUUID();
        MaterialDTO material = new MaterialDTO(
                materialId, "Guia", "Leitura", faseId, "Metodologia", true, Instant.now(),
                new ArquivoDTO(arquivoId, "guia.pdf", "application/pdf", 1L, professor.getId()));
        given(materialService.publicar(
                eq(professor.getId()), org.mockito.ArgumentMatchers.any(), eq("Guia"), eq("Leitura"),
                eq(faseId), eq("Metodologia"))).willReturn(material);

        mockMvc.perform(multipart("/api/biblioteca/materiais")
                        .file("arquivo", "conteudo".getBytes())
                        .param("titulo", "Guia")
                        .param("descricao", "Leitura")
                        .param("faseId", faseId.toString())
                        .param("categoria", "Metodologia")
                        .header("Authorization", token(professor)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.titulo").value("Guia"))
                .andExpect(jsonPath("$.arquivo.id").value(arquivoId.toString()));
    }

    @Test
    void listaOpcoesParaProfessor() throws Exception {
        given(materialService.listarOpcoes()).willReturn(new OpcoesBibliotecaDTO(java.util.List.of(), java.util.List.of("Metodologia")));

        mockMvc.perform(get("/api/biblioteca/opcoes").header("Authorization", token(professor)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.categorias[0]").value("Metodologia"));
    }

    @Test
    void alunoConsultaCatalogo() throws Exception {
        Usuario aluno = new Usuario("Aluno", "aluno@ufpr.br", "hash", Papel.ALUNO);
        given(materialService.buscar("guia", null, null)).willReturn(java.util.List.of());

        mockMvc.perform(get("/api/biblioteca/materiais")
                        .param("termo", "guia")
                        .header("Authorization", token(aluno)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void alunoConsultaRecomendacoes() throws Exception {
        Usuario aluno = new Usuario("Aluno", "aluno@ufpr.br", "hash", Papel.ALUNO);
        given(materialService.recomendarPara(eq(aluno.getId()))).willReturn(java.util.List.of());

        mockMvc.perform(get("/api/biblioteca/materiais/recomendados")
                        .header("Authorization", token(aluno)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void alunoReproduzVideoEmModoInline() throws Exception {
        UUID materialId = UUID.randomUUID();
        UUID arquivoId = UUID.randomUUID();
        Usuario aluno = new Usuario("Aluno", "aluno@ufpr.br", "hash", Papel.ALUNO);
        MaterialDTO material = new MaterialDTO(materialId, "Aula", "Video", null, null, true, Instant.now(),
                new ArquivoDTO(arquivoId, "aula.mp4", "video/mp4", 2, aluno.getId()));
        given(materialService.obterParaReproducao(eq(materialId), eq(aluno.getId()), eq(false))).willReturn(material);
        given(arquivoFacade.abrirConteudo(arquivoId)).willReturn(new java.io.ByteArrayInputStream(new byte[] {1, 2}));

        mockMvc.perform(get("/api/biblioteca/materiais/{id}/reproducao", materialId)
                        .header("Authorization", token(aluno)))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", "inline; filename=\"aula.mp4\""))
                .andExpect(content().contentType("video/mp4"));
    }

    @Test
    void professorConsultaEstatisticas() throws Exception {
        given(materialService.estatisticas(eq(professor.getId())))
                .willReturn(new EstatisticasBibliotecaDTO(0, 0, 0, null, java.util.List.of(), java.util.List.of()));

        mockMvc.perform(get("/api/biblioteca/estatisticas")
                        .header("Authorization", token(professor)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalMateriais").value(0));
    }

    @Test
    void professorConsultaOsPropriosMateriaisIncluindoOcultos() throws Exception {
        Usuario aluno = new Usuario("Aluno", "aluno@ufpr.br", "hash", Papel.ALUNO);

        mockMvc.perform(get("/api/biblioteca/meus-materiais")
                        .header("Authorization", token(professor)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
        mockMvc.perform(get("/api/biblioteca/meus-materiais")
                        .header("Authorization", token(aluno)))
                .andExpect(status().isForbidden());
    }

    @Test
    void professorAtualizaMetadados() throws Exception {
        UUID materialId = UUID.randomUUID();
        UUID faseId = UUID.randomUUID();
        given(materialService.atualizarMetadados(eq(professor.getId()), eq(materialId),
                eq(new AtualizacaoMaterialRequest("Novo", "Texto", faseId, "Tipo"))))
                .willReturn(new MaterialDTO(materialId, "Novo", "Texto", faseId, "Tipo", true, Instant.now(),
                        new ArquivoDTO(UUID.randomUUID(), "guia.pdf", "application/pdf", 1, professor.getId())));

        mockMvc.perform(put("/api/biblioteca/materiais/{id}", materialId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titulo\":\"Novo\",\"descricao\":\"Texto\",\"faseId\":\"" + faseId
                                + "\",\"categoria\":\"Tipo\"}")
                        .header("Authorization", token(professor)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Novo"));
    }

    @Test
    void professorRemoveMaterial() throws Exception {
        mockMvc.perform(delete("/api/biblioteca/materiais/{id}", UUID.randomUUID())
                        .header("Authorization", token(professor)))
                .andExpect(status().isNoContent());
    }

    private String token(Usuario usuario) {
        return "Bearer " + jwtService.gerarToken(usuario);
    }
}

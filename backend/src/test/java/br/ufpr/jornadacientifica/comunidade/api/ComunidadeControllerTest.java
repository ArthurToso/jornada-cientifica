package br.ufpr.jornadacientifica.comunidade.api;

import br.ufpr.jornadacientifica.comum.excecao.RecursoNaoEncontradoException;
import br.ufpr.jornadacientifica.comunidade.aplicacao.ComentarioInvalidoException;
import br.ufpr.jornadacientifica.comunidade.aplicacao.ComentarioService;
import br.ufpr.jornadacientifica.comunidade.aplicacao.PostagemInvalidaException;
import br.ufpr.jornadacientifica.comunidade.aplicacao.PostagemService;
import br.ufpr.jornadacientifica.identidade.dominio.Papel;
import br.ufpr.jornadacientifica.identidade.dominio.Usuario;
import br.ufpr.jornadacientifica.identidade.infra.seguranca.JwtService;
import br.ufpr.jornadacientifica.identidade.infra.seguranca.SecurityConfig;
import br.ufpr.jornadacientifica.jornada.api.FaseResumoDTO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ComunidadeController.class)
@Import({SecurityConfig.class, JwtService.class})
@TestPropertySource(properties = {
        "jornada.jwt.segredo=chave-de-teste-bem-longa-para-hmac-sha256-funcionar-direito",
        "jornada.jwt.expiracao-minutos=60"
})
class ComunidadeControllerTest {

    private static final String DELTA = "{\"ops\":[{\"insert\":\"Oi\\n\"}]}";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private PostagemService postagemService;

    @MockitoBean
    private ComentarioService comentarioService;

    private final Usuario aluno = new Usuario("Ana Souza", "ana@ufpr.br", "hash", Papel.ALUNO);
    private final Usuario professor = new Usuario("Professora Carla", "carla@ufpr.br", "hash", Papel.PROFESSOR);

    @Test
    void semTokenNaoAcessaOForum() throws Exception {
        mockMvc.perform(get("/api/comunidade/postagens"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void alunoPublicaComOIdDoToken() throws Exception {
        UUID faseId = UUID.randomUUID();
        PostagemDTO criada = postagemDTO(UUID.randomUUID(), faseId, aluno);
        given(postagemService.publicar(eq(aluno.getId()), eq(false), any(NovaPostagemRequest.class))).willReturn(criada);

        mockMvc.perform(post("/api/comunidade/postagens")
                        .header("Authorization", token(aluno))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo("Duvida", faseId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.titulo").value("Duvida"))
                .andExpect(jsonPath("$.nomeAutor").value("Ana Souza"));
    }

    @Test
    void professorTambemPublica() throws Exception {
        UUID faseId = UUID.randomUUID();
        given(postagemService.publicar(eq(professor.getId()), eq(true), any(NovaPostagemRequest.class)))
                .willReturn(postagemDTO(UUID.randomUUID(), faseId, professor));

        mockMvc.perform(post("/api/comunidade/postagens")
                        .header("Authorization", token(professor))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo("Aviso", faseId)))
                .andExpect(status().isCreated());
    }

    @Test
    void semFaseE400SemChamarOService() throws Exception {
        mockMvc.perform(post("/api/comunidade/postagens")
                        .header("Authorization", token(aluno))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titulo\":\"Duvida\",\"conteudo\":\"" + deltaComoStringJson() + "\"}"))
                .andExpect(status().isBadRequest());
        verify(postagemService, never()).publicar(any(), anyBoolean(), any());
    }

    @Test
    void postagemRecusadaPeloServiceE400() throws Exception {
        UUID faseId = UUID.randomUUID();
        given(postagemService.publicar(eq(aluno.getId()), eq(false), any(NovaPostagemRequest.class)))
                .willThrow(new PostagemInvalidaException("A fase informada nao existe."));

        mockMvc.perform(post("/api/comunidade/postagens")
                        .header("Authorization", token(aluno))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo("Duvida", faseId)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void listaAsPostagens() throws Exception {
        PostagemResumoDTO resumo = new PostagemResumoDTO(
                UUID.randomUUID(), "Duvida", UUID.randomUUID(), 1, "Aprendiz de Titulo",
                aluno.getId(), "Ana Souza", Instant.parse("2026-10-10T12:00:00Z"), false);
        given(postagemService.listar()).willReturn(List.of(resumo));

        mockMvc.perform(get("/api/comunidade/postagens").header("Authorization", token(professor)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].titulo").value("Duvida"))
                .andExpect(jsonPath("$[0].nomeFase").value("Aprendiz de Titulo"))
                .andExpect(jsonPath("$[0].conteudo").doesNotExist());
    }

    @Test
    void listaAsFasesParaOSeletor() throws Exception {
        UUID faseId = UUID.randomUUID();
        given(postagemService.listarFases())
                .willReturn(List.of(new FaseResumoDTO(faseId, 1, "Aprendiz de Titulo")));

        mockMvc.perform(get("/api/comunidade/fases").header("Authorization", token(aluno)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(faseId.toString()))
                .andExpect(jsonPath("$[0].nome").value("Aprendiz de Titulo"));
    }

    @Test
    void abreAPostagemCompleta() throws Exception {
        UUID postagemId = UUID.randomUUID();
        given(postagemService.obter(eq(postagemId), any(), anyBoolean()))
                .willReturn(postagemDTO(postagemId, UUID.randomUUID(), aluno));

        mockMvc.perform(get("/api/comunidade/postagens/" + postagemId).header("Authorization", token(aluno)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.conteudo").value(DELTA));
    }

    @Test
    void postagemInexistenteE404() throws Exception {
        UUID postagemId = UUID.randomUUID();
        given(postagemService.obter(eq(postagemId), any(), anyBoolean()))
                .willThrow(new RecursoNaoEncontradoException("Postagem nao encontrada."));

        mockMvc.perform(get("/api/comunidade/postagens/" + postagemId).header("Authorization", token(aluno)))
                .andExpect(status().isNotFound());
    }

    // --- comentarios (JC0059) -------------------------------------------------

    @Test
    void alunoComentaComOIdDoToken() throws Exception {
        UUID postagemId = UUID.randomUUID();
        ComentarioDTO criado = new ComentarioDTO(
                UUID.randomUUID(), postagemId, aluno.getId(), "Ana Souza", "Boa pergunta!",
                Instant.parse("2026-10-13T12:00:00Z"), true);
        given(comentarioService.comentar(eq(aluno.getId()), eq(postagemId), any(NovoComentarioRequest.class)))
                .willReturn(criado);

        mockMvc.perform(post("/api/comunidade/postagens/" + postagemId + "/comentarios")
                        .header("Authorization", token(aluno))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"conteudo\":\"Boa pergunta!\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.conteudo").value("Boa pergunta!"))
                .andExpect(jsonPath("$.nomeAutor").value("Ana Souza"));
    }

    @Test
    void comentarioVazioE400SemChamarOService() throws Exception {
        mockMvc.perform(post("/api/comunidade/postagens/" + UUID.randomUUID() + "/comentarios")
                        .header("Authorization", token(aluno))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"conteudo\":\"   \"}"))
                .andExpect(status().isBadRequest());
        verify(comentarioService, never()).comentar(any(), any(), any());
    }

    @Test
    void comentarioLongoDemaisE400() throws Exception {
        UUID postagemId = UUID.randomUUID();
        given(comentarioService.comentar(eq(aluno.getId()), eq(postagemId), any(NovoComentarioRequest.class)))
                .willThrow(new ComentarioInvalidoException("comentario passa de 500 caracteres"));

        mockMvc.perform(post("/api/comunidade/postagens/" + postagemId + "/comentarios")
                        .header("Authorization", token(aluno))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"conteudo\":\"" + "a".repeat(501) + "\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void comentarEmPostagemInexistenteE404() throws Exception {
        UUID postagemId = UUID.randomUUID();
        given(comentarioService.comentar(eq(professor.getId()), eq(postagemId), any(NovoComentarioRequest.class)))
                .willThrow(new RecursoNaoEncontradoException("Postagem nao encontrada."));

        mockMvc.perform(post("/api/comunidade/postagens/" + postagemId + "/comentarios")
                        .header("Authorization", token(professor))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"conteudo\":\"Oi\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void listaOsComentariosDaPostagem() throws Exception {
        UUID postagemId = UUID.randomUUID();
        given(comentarioService.listar(eq(postagemId), any(), anyBoolean())).willReturn(List.of(
                new ComentarioDTO(UUID.randomUUID(), postagemId, aluno.getId(), "Ana Souza", "Primeiro",
                        Instant.parse("2026-10-13T10:00:00Z"), false),
                new ComentarioDTO(UUID.randomUUID(), postagemId, professor.getId(), "Professora Carla", "Segundo",
                        Instant.parse("2026-10-13T11:00:00Z"), false)));

        mockMvc.perform(get("/api/comunidade/postagens/" + postagemId + "/comentarios")
                        .header("Authorization", token(aluno)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].conteudo").value("Primeiro"))
                .andExpect(jsonPath("$[1].nomeAutor").value("Professora Carla"));
    }

    @Test
    void semTokenNaoComenta() throws Exception {
        mockMvc.perform(post("/api/comunidade/postagens/" + UUID.randomUUID() + "/comentarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"conteudo\":\"Oi\"}"))
                .andExpect(status().isUnauthorized());
    }

    // --- exclusao (JC0060) -----------------------------------------------------

    @Test
    void autorExcluiAPostagem() throws Exception {
        UUID postagemId = UUID.randomUUID();

        mockMvc.perform(delete("/api/comunidade/postagens/" + postagemId).header("Authorization", token(aluno)))
                .andExpect(status().isNoContent());
        verify(postagemService).excluir(postagemId, aluno.getId(), false);
    }

    @Test
    void professorExcluiComOPapelDoToken() throws Exception {
        UUID postagemId = UUID.randomUUID();

        mockMvc.perform(delete("/api/comunidade/postagens/" + postagemId).header("Authorization", token(professor)))
                .andExpect(status().isNoContent());
        verify(postagemService).excluir(postagemId, professor.getId(), true);
    }

    @Test
    void quemNaoPodeExcluirPostagemRecebe403() throws Exception {
        UUID postagemId = UUID.randomUUID();
        willThrow(new AccessDeniedException("So o autor ou um professor exclui esta postagem."))
                .given(postagemService).excluir(postagemId, aluno.getId(), false);

        mockMvc.perform(delete("/api/comunidade/postagens/" + postagemId).header("Authorization", token(aluno)))
                .andExpect(status().isForbidden());
    }

    @Test
    void excluirPostagemInexistenteE404() throws Exception {
        UUID postagemId = UUID.randomUUID();
        willThrow(new RecursoNaoEncontradoException("Postagem nao encontrada."))
                .given(postagemService).excluir(postagemId, professor.getId(), true);

        mockMvc.perform(delete("/api/comunidade/postagens/" + postagemId).header("Authorization", token(professor)))
                .andExpect(status().isNotFound());
    }

    @Test
    void semTokenNaoExclui() throws Exception {
        mockMvc.perform(delete("/api/comunidade/postagens/" + UUID.randomUUID()))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(delete("/api/comunidade/comentarios/" + UUID.randomUUID()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void autorExcluiOComentario() throws Exception {
        UUID comentarioId = UUID.randomUUID();

        mockMvc.perform(delete("/api/comunidade/comentarios/" + comentarioId).header("Authorization", token(aluno)))
                .andExpect(status().isNoContent());
        verify(comentarioService).excluir(comentarioId, aluno.getId(), false);
    }

    @Test
    void quemNaoPodeExcluirComentarioRecebe403() throws Exception {
        UUID comentarioId = UUID.randomUUID();
        willThrow(new AccessDeniedException("So o autor ou um professor exclui este comentario."))
                .given(comentarioService).excluir(comentarioId, aluno.getId(), false);

        mockMvc.perform(delete("/api/comunidade/comentarios/" + comentarioId).header("Authorization", token(aluno)))
                .andExpect(status().isForbidden());
    }

    @Test
    void aPostagemAbertaDizSeOUsuarioPodeExcluir() throws Exception {
        UUID postagemId = UUID.randomUUID();
        given(postagemService.obter(postagemId, aluno.getId(), false))
                .willReturn(new PostagemDTO(
                        postagemId, "Duvida", UUID.randomUUID(), 1, "Aprendiz de Titulo",
                        aluno.getId(), "Ana Souza", Instant.parse("2026-10-14T12:00:00Z"), DELTA, true, false, false));

        mockMvc.perform(get("/api/comunidade/postagens/" + postagemId).header("Authorization", token(aluno)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.podeExcluir").value(true));
    }

    private PostagemDTO postagemDTO(UUID postagemId, UUID faseId, Usuario autor) {
        return new PostagemDTO(
                postagemId, "Duvida", faseId, 1, "Aprendiz de Titulo",
                autor.getId(), autor.getNomeCompleto(), Instant.parse("2026-10-10T12:00:00Z"), DELTA, false, false, false);
    }

    private String corpo(String titulo, UUID faseId) {
        return "{\"titulo\":\"" + titulo + "\",\"faseId\":\"" + faseId
                + "\",\"conteudo\":\"" + deltaComoStringJson() + "\"}";
    }

    /** O Delta vai dentro de uma string JSON: barras e aspas precisam de escape. */
    private String deltaComoStringJson() {
        return DELTA.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private String token(Usuario usuario) {
        return "Bearer " + jwtService.gerarToken(usuario);
    }

    // --- fixacao (JC0061, RF61) ------------------------------------------------

    @Test
    void professorFixaAPostagem() throws Exception {
        UUID postagemId = UUID.randomUUID();
        given(postagemService.definirFixacao(postagemId, true, professor.getId()))
                .willReturn(new PostagemDTO(
                        postagemId, "Aviso", UUID.randomUUID(), 1, "Aprendiz de Titulo",
                        aluno.getId(), "Ana Souza", Instant.parse("2026-10-14T12:00:00Z"), DELTA,
                        true, true, true));

        mockMvc.perform(put("/api/comunidade/postagens/" + postagemId + "/fixacao")
                        .header("Authorization", token(professor))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fixada\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fixada").value(true));
    }

    @Test
    void alunoNaoFixa() throws Exception {
        mockMvc.perform(put("/api/comunidade/postagens/" + UUID.randomUUID() + "/fixacao")
                        .header("Authorization", token(aluno))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fixada\":true}"))
                .andExpect(status().isForbidden());
        verify(postagemService, never()).definirFixacao(any(), anyBoolean(), any());
    }

    @Test
    void corpoSemFixadaE400() throws Exception {
        mockMvc.perform(put("/api/comunidade/postagens/" + UUID.randomUUID() + "/fixacao")
                        .header("Authorization", token(professor))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
        verify(postagemService, never()).definirFixacao(any(), anyBoolean(), any());
    }
}

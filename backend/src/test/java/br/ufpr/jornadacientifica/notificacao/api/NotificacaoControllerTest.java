package br.ufpr.jornadacientifica.notificacao.api;

import br.ufpr.jornadacientifica.comum.excecao.RecursoNaoEncontradoException;
import br.ufpr.jornadacientifica.identidade.dominio.Papel;
import br.ufpr.jornadacientifica.identidade.dominio.Usuario;
import br.ufpr.jornadacientifica.identidade.infra.seguranca.JwtService;
import br.ufpr.jornadacientifica.identidade.infra.seguranca.SecurityConfig;
import br.ufpr.jornadacientifica.notificacao.aplicacao.NotificacaoService;
import br.ufpr.jornadacientifica.notificacao.aplicacao.PaginacaoInvalidaException;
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

import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * O sino na fatia web: os dois papeis entram, sem token nao entra, e o destinatario de
 * toda consulta e o usuario do token — nunca um id da requisicao (regra 6).
 */
@WebMvcTest(NotificacaoController.class)
@Import({SecurityConfig.class, JwtService.class})
@TestPropertySource(properties = {
        "jornada.jwt.segredo=chave-de-teste-bem-longa-para-hmac-sha256-funcionar-direito",
        "jornada.jwt.expiracao-minutos=60"
})
class NotificacaoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private NotificacaoService notificacaoService;

    private final Usuario aluno = new Usuario("Aluno Um", "aluno1@ufpr.br", "hash", Papel.ALUNO);
    private final Usuario professor = new Usuario("Professora Ana", "ana@ufpr.br", "hash", Papel.PROFESSOR);

    @Test
    void semTokenResponde401() throws Exception {
        mockMvc.perform(get("/api/notificacoes/nao-lidas")).andExpect(status().isUnauthorized());
    }

    @Test
    void alunoListaAsPropriasNotificacoes() throws Exception {
        NotificacaoDTO aviso = new NotificacaoDTO(
                UUID.randomUUID(), "AVALIACAO_REVISAO", "Revisão pedida: Introdução",
                "O professor pediu ajustes. Leia o parecer e envie uma nova versão.",
                "/aluno/fases/f/etapas/e/resultado", false, Instant.parse("2026-09-25T12:00:00Z"));
        given(notificacaoService.listar(aluno.getId(), 0, 10))
                .willReturn(new PaginaDeNotificacoesDTO(List.of(aviso), 0, 10, 1));

        mockMvc.perform(get("/api/notificacoes").header("Authorization", bearer(aluno)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.itens[0].titulo").value("Revisão pedida: Introdução"))
                .andExpect(jsonPath("$.itens[0].lida").value(false))
                .andExpect(jsonPath("$.total").value(1));
    }

    @Test
    void professorTambemTemSino() throws Exception {
        given(notificacaoService.contarNaoLidas(professor.getId())).willReturn(new ContagemDeNaoLidasDTO(0));

        mockMvc.perform(get("/api/notificacoes/nao-lidas").header("Authorization", bearer(professor)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.naoLidas").value(0));
    }

    /** Regra 6: marcar a notificacao de outro usuario responde 404, sem confirmar que ela existe. */
    @Test
    void naoMarcaNotificacaoDeOutroUsuario() throws Exception {
        UUID notificacaoDeOutro = UUID.randomUUID();
        willThrow(new RecursoNaoEncontradoException("Notificacao nao encontrada."))
                .given(notificacaoService).marcarComoLida(aluno.getId(), notificacaoDeOutro);

        mockMvc.perform(post("/api/notificacoes/" + notificacaoDeOutro + "/lida").header("Authorization", bearer(aluno)))
                .andExpect(status().isNotFound());
    }

    @Test
    void marcarTodasUsaOUsuarioDoToken() throws Exception {
        mockMvc.perform(post("/api/notificacoes/lidas").header("Authorization", bearer(aluno)))
                .andExpect(status().isNoContent());

        verify(notificacaoService).marcarTodasComoLidas(aluno.getId());
    }

    @Test
    void paginacaoInvalidaResponde400() throws Exception {
        given(notificacaoService.listar(aluno.getId(), 0, 500))
                .willThrow(new PaginacaoInvalidaException("tamanho deve ficar entre 1 e 50."));

        mockMvc.perform(get("/api/notificacoes?tamanho=500").header("Authorization", bearer(aluno)))
                .andExpect(status().isBadRequest());
    }

    private String bearer(Usuario usuario) {
        return "Bearer " + jwtService.gerarToken(usuario);
    }
}

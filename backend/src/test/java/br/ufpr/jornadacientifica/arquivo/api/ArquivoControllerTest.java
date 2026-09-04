package br.ufpr.jornadacientifica.arquivo.api;

import br.ufpr.jornadacientifica.arquivo.aplicacao.ArquivoService;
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

import java.io.ByteArrayInputStream;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Cobre a autorizacao de download na fatia web. Ate a Fase 1 este endpoint so servia
 * anexo de orientacao e bastava estar logado; a partir do momento em que o aluno
 * entrega PDFs, o mesmo endpoint passa a servir producao privada e um aluno nao pode
 * baixar o material de outro so trocando o UUID da URL (regra 6).
 */
@WebMvcTest(ArquivoController.class)
@Import({SecurityConfig.class, JwtService.class})
@TestPropertySource(properties = {
        "jornada.jwt.segredo=chave-de-teste-bem-longa-para-hmac-sha256-funcionar-direito",
        "jornada.jwt.expiracao-minutos=60"
})
class ArquivoControllerTest {

    private final UUID arquivoId = UUID.randomUUID();

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private ArquivoService arquivoService;

    private void arquivoExiste() {
        given(arquivoService.obterMetadado(arquivoId)).willReturn(Optional.of(
                new ArquivoDTO(arquivoId, "artigo.pdf", "application/pdf", 1024L, UUID.randomUUID())));
    }

    @Test
    void deveResponderQuatroZeroUmSemToken() throws Exception {
        mockMvc.perform(get("/api/arquivos/" + arquivoId))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void deveRecusarDownloadDeArquivoQueNaoPertenceAoAluno() throws Exception {
        arquivoExiste();
        given(arquivoService.podeSerBaixadoPor(eq(arquivoId), any(UUID.class), anyBoolean()))
                .willReturn(false);

        Usuario aluno = new Usuario("Aluno Dois", "aluno2@ufpr.br", "hash", Papel.ALUNO);
        String token = jwtService.gerarToken(aluno);

        mockMvc.perform(get("/api/arquivos/" + arquivoId).header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void devePermitirDownloadQuandoOArquivoEhLiberadoParaOUsuario() throws Exception {
        arquivoExiste();
        given(arquivoService.podeSerBaixadoPor(eq(arquivoId), any(UUID.class), anyBoolean()))
                .willReturn(true);
        given(arquivoService.abrirConteudo(arquivoId))
                .willReturn(new ByteArrayInputStream("conteudo".getBytes()));

        Usuario aluno = new Usuario("Aluno Um", "aluno1@ufpr.br", "hash", Papel.ALUNO);
        String token = jwtService.gerarToken(aluno);

        mockMvc.perform(get("/api/arquivos/" + arquivoId).header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    /** O 404 vem antes da checagem de permissao, e nao revela se o id existe. */
    @Test
    void deveResponderQuatroZeroQuatroQuandoOArquivoNaoExiste() throws Exception {
        given(arquivoService.obterMetadado(arquivoId)).willReturn(Optional.empty());

        Usuario aluno = new Usuario("Aluno Um", "aluno1@ufpr.br", "hash", Papel.ALUNO);
        String token = jwtService.gerarToken(aluno);

        mockMvc.perform(get("/api/arquivos/" + arquivoId).header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());
    }
}

package br.ufpr.jornadacientifica.arquivo.api;

import br.ufpr.jornadacientifica.arquivo.aplicacao.ArquivoInvalidoException;
import br.ufpr.jornadacientifica.arquivo.aplicacao.FotoDePerfil;
import br.ufpr.jornadacientifica.arquivo.aplicacao.FotoDePerfilService;
import br.ufpr.jornadacientifica.comum.excecao.RecursoNaoEncontradoException;
import br.ufpr.jornadacientifica.identidade.dominio.Papel;
import br.ufpr.jornadacientifica.identidade.dominio.Usuario;
import br.ufpr.jornadacientifica.identidade.infra.seguranca.JwtService;
import br.ufpr.jornadacientifica.identidade.infra.seguranca.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.io.ByteArrayInputStream;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(FotoDePerfilController.class)
@Import({SecurityConfig.class, JwtService.class})
@TestPropertySource(properties = {
        "jornada.jwt.segredo=chave-de-teste-bem-longa-para-hmac-sha256-funcionar-direito",
        "jornada.jwt.expiracao-minutos=60"
})
class FotoDePerfilControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private FotoDePerfilService fotoDePerfilService;

    private final Usuario aluno = new Usuario("Ana Souza", "ana@ufpr.br", "hash", Papel.ALUNO);

    private final MockMultipartFile foto =
            new MockMultipartFile("foto", "eu.png", "image/png", new byte[] {(byte) 0x89, 0x50});

    /** PUT com multipart: o MockMvc monta como POST e o .with troca o metodo. */
    private org.springframework.test.web.servlet.request.MockMultipartHttpServletRequestBuilder putFoto() {
        org.springframework.test.web.servlet.request.MockMultipartHttpServletRequestBuilder pedido =
                multipart("/api/arquivos/fotos-de-perfil/eu").file(foto);
        pedido.with(requisicao -> {
            requisicao.setMethod("PUT");
            return requisicao;
        });
        return pedido;
    }

    @Test
    void trocaAFotoDoUsuarioDoToken() throws Exception {
        mockMvc.perform(putFoto().header("Authorization", token(aluno)))
                .andExpect(status().isNoContent());
        verify(fotoDePerfilService).trocar(eq(aluno.getId()), any());
    }

    @Test
    void fotoRecusadaE400() throws Exception {
        willThrow(new ArquivoInvalidoException("A foto precisa ser PNG ou JPEG."))
                .given(fotoDePerfilService).trocar(eq(aluno.getId()), any());

        mockMvc.perform(putFoto().header("Authorization", token(aluno)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void semTokenNaoTrocaNemVe() throws Exception {
        mockMvc.perform(putFoto()).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/arquivos/fotos-de-perfil/" + UUID.randomUUID()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void removeAFotoDoUsuarioDoToken() throws Exception {
        mockMvc.perform(delete("/api/arquivos/fotos-de-perfil/eu").header("Authorization", token(aluno)))
                .andExpect(status().isNoContent());
        verify(fotoDePerfilService).remover(aluno.getId());
    }

    @Test
    void mostraAFotoDeOutroUsuarioInline() throws Exception {
        UUID outro = UUID.randomUUID();
        given(fotoDePerfilService.abrir(outro)).willReturn(
                new FotoDePerfil(new ByteArrayInputStream(new byte[] {1, 2, 3}), "image/png", 3L));

        mockMvc.perform(get("/api/arquivos/fotos-de-perfil/" + outro).header("Authorization", token(aluno)))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", "inline"))
                .andExpect(content().contentType("image/png"))
                .andExpect(content().bytes(new byte[] {1, 2, 3}));
    }

    @Test
    void semFotoE404() throws Exception {
        UUID outro = UUID.randomUUID();
        given(fotoDePerfilService.abrir(outro)).willThrow(new RecursoNaoEncontradoException("Usuario sem foto de perfil."));

        mockMvc.perform(get("/api/arquivos/fotos-de-perfil/" + outro).header("Authorization", token(aluno)))
                .andExpect(status().isNotFound());
    }

    private String token(Usuario usuario) {
        return "Bearer " + jwtService.gerarToken(usuario);
    }
}

package br.ufpr.jornadacientifica.arquivo.api;

import br.ufpr.jornadacientifica.arquivo.aplicacao.ArquivoService;
import br.ufpr.jornadacientifica.comum.excecao.RecursoNaoEncontradoException;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/arquivos")
public class ArquivoController {

    private final ArquivoService arquivoService;

    public ArquivoController(ArquivoService arquivoService) {
        this.arquivoService = arquivoService;
    }

    /**
     * Baixa o conteudo de um arquivo (hoje, o anexo da orientacao do professor).
     * Aluno e professor autenticados podem baixar. RF10, RF13.
     */
    @GetMapping("/{arquivoId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<InputStreamResource> baixar(@PathVariable UUID arquivoId) {
        ArquivoDTO metadado = arquivoService.obterMetadado(arquivoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Arquivo nao encontrado."));

        InputStreamResource conteudo = new InputStreamResource(arquivoService.abrirConteudo(arquivoId));

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + metadado.nomeOriginal() + "\"")
                .contentType(MediaType.parseMediaType(metadado.tipoConteudo()))
                .contentLength(metadado.tamanhoBytes())
                .body(conteudo);
    }
}

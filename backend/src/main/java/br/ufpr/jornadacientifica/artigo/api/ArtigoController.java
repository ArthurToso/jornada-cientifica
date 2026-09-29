package br.ufpr.jornadacientifica.artigo.api;

import br.ufpr.jornadacientifica.artigo.aplicacao.ExportacaoArtigoService;
import br.ufpr.jornadacientifica.identidade.api.UsuarioAutenticado;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/artigo")
public class ArtigoController {

    private final ExportacaoArtigoService exportacaoArtigoService;

    public ArtigoController(ExportacaoArtigoService exportacaoArtigoService) {
        this.exportacaoArtigoService = exportacaoArtigoService;
    }

    /** Exporta a versão atual do artigo em pacote compatível com Overleaf. JC0068. */
    @GetMapping("/exportacao")
    @PreAuthorize("hasRole('ALUNO')")
    public ResponseEntity<byte[]> exportar(@AuthenticationPrincipal UsuarioAutenticado usuario) {
        PacoteArtigoDTO pacote = exportacaoArtigoService.exportarParaOverleaf(usuario.id());
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.setContentDisposition(ContentDisposition.attachment().filename(pacote.nomeArquivo()).build());
        return ResponseEntity.ok().headers(headers).body(pacote.conteudo());
    }
}

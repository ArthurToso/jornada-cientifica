package br.ufpr.jornadacientifica.artigo.api;

import br.ufpr.jornadacientifica.artigo.aplicacao.EdicaoFinalService;
import br.ufpr.jornadacientifica.artigo.aplicacao.ExportacaoArtigoService;
import br.ufpr.jornadacientifica.artigo.aplicacao.ReferenciaBibliograficaService;
import br.ufpr.jornadacientifica.artigo.aplicacao.FiguraService;
import br.ufpr.jornadacientifica.artigo.aplicacao.ArtigoPreviewService;
import br.ufpr.jornadacientifica.identidade.api.UsuarioAutenticado;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import jakarta.validation.Valid;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/artigo")
public class ArtigoController {

    private final ExportacaoArtigoService exportacaoArtigoService;
    private final ReferenciaBibliograficaService referenciaService;
    private final FiguraService figuraService;
    private final ArtigoPreviewService artigoPreviewService;
    private final EdicaoFinalService edicaoFinalService;

    public ArtigoController(
            ExportacaoArtigoService exportacaoArtigoService,
            ReferenciaBibliograficaService referenciaService,
            FiguraService figuraService,
            ArtigoPreviewService artigoPreviewService,
            EdicaoFinalService edicaoFinalService) {
        this.exportacaoArtigoService = exportacaoArtigoService;
        this.referenciaService = referenciaService;
        this.figuraService = figuraService;
        this.artigoPreviewService = artigoPreviewService;
        this.edicaoFinalService = edicaoFinalService;
    }

    /**
     * Rascunho da edicao final: o artigo inteiro, uma secao por etapa de origem, com o
     * texto de onde o aluno parou e o valor atual da origem para reimportar. O envio
     * usa o endpoint de submissao comum. RF86, JC0066, ADR-014.
     */
    @GetMapping("/edicao-final")
    @PreAuthorize("hasRole('ALUNO')")
    public EdicaoFinalDTO obterEdicaoFinal(@AuthenticationPrincipal UsuarioAutenticado usuario) {
        return edicaoFinalService.montarRascunho(usuario.id());
    }

    /** Monta o preview interno do artigo ate a fase solicitada. JC0094, ADR-011. */
    @GetMapping(value = "/preview", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('ALUNO')")
    public ArtigoPreviewDTO visualizar(
            @AuthenticationPrincipal UsuarioAutenticado usuario,
            @RequestParam(defaultValue = "5") int fase) {
        return artigoPreviewService.gerar(usuario.id(), fase);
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

    @GetMapping("/referencias")
    @PreAuthorize("hasRole('ALUNO')")
    public List<ReferenciaBibliograficaDTO> listarReferencias(@AuthenticationPrincipal UsuarioAutenticado usuario) {
        return referenciaService.listar(usuario.id());
    }

    @PostMapping("/referencias")
    @PreAuthorize("hasRole('ALUNO')")
    public ReferenciaBibliograficaDTO cadastrarReferencia(
            @AuthenticationPrincipal UsuarioAutenticado usuario,
            @Valid @RequestBody NovaReferenciaBibliograficaRequest request) {
        return referenciaService.cadastrar(usuario.id(), request);
    }

    @GetMapping("/etapas/{etapaId}/figuras")
    @PreAuthorize("hasRole('ALUNO')")
    public List<FiguraDTO> listarFiguras(
            @AuthenticationPrincipal UsuarioAutenticado usuario, @PathVariable UUID etapaId) {
        return figuraService.listar(usuario.id(), etapaId);
    }

    @PostMapping(path = "/etapas/{etapaId}/figuras", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('ALUNO')")
    public FiguraDTO cadastrarFigura(
            @AuthenticationPrincipal UsuarioAutenticado usuario,
            @PathVariable UUID etapaId,
            @RequestParam("arquivo") MultipartFile arquivo,
            @RequestParam("legenda") String legenda,
            @RequestParam(value = "fonte", required = false) String fonte) {
        return figuraService.cadastrar(usuario.id(), etapaId, arquivo, legenda, fonte);
    }
}

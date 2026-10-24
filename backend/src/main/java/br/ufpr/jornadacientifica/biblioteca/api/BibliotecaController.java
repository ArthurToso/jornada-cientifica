package br.ufpr.jornadacientifica.biblioteca.api;

import br.ufpr.jornadacientifica.arquivo.ArquivoFacade;
import br.ufpr.jornadacientifica.biblioteca.aplicacao.MaterialService;
import br.ufpr.jornadacientifica.identidade.api.UsuarioAutenticado;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import java.io.InputStream;
import java.util.List;

import java.util.UUID;

@RestController
@RequestMapping("/api/biblioteca")
public class BibliotecaController {

    private final MaterialService materialService;
    private final ArquivoFacade arquivoFacade;

    public BibliotecaController(MaterialService materialService, ArquivoFacade arquivoFacade) {
        this.materialService = materialService;
        this.arquivoFacade = arquivoFacade;
    }

    /** Publica material de apoio com seus metadados. RF37, RF38. */
    @PostMapping(path = "/materiais", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('PROFESSOR')")
    @ResponseStatus(HttpStatus.CREATED)
    public MaterialDTO publicar(
            @AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado,
            @RequestParam("arquivo") MultipartFile arquivo,
            @RequestParam("titulo") String titulo,
            @RequestParam("descricao") String descricao,
            @RequestParam(value = "faseId", required = false) UUID faseId,
            @RequestParam(value = "categoria", required = false) String categoria) {
        return materialService.publicar(
                usuarioAutenticado.id(), arquivo, titulo, descricao, faseId, categoria);
    }

    /** Fases e categorias existentes para montar os filtros de Biblioteca. RF38, RF50. */
    @GetMapping("/opcoes")
    @PreAuthorize("hasAnyRole('ALUNO', 'PROFESSOR')")
    public OpcoesBibliotecaDTO listarOpcoes() {
        return materialService.listarOpcoes();
    }

    /** Materiais visiveis ao aluno, com busca por titulo ou descricao e filtro por fase e categoria. RF40, RF50. */
    @GetMapping("/materiais")
    @PreAuthorize("hasAnyRole('ALUNO', 'PROFESSOR')")
    public List<MaterialDTO> buscar(
            @RequestParam(value = "termo", required = false) String termo,
            @RequestParam(value = "faseId", required = false) UUID faseId,
            @RequestParam(value = "categoria", required = false) String categoria) {
        return materialService.buscar(termo, faseId, categoria);
    }

    /** Lista materiais do professor, inclusive ocultos, para a gestão da Biblioteca. RF37, RF38. */
    @GetMapping("/meus-materiais")
    @PreAuthorize("hasRole('PROFESSOR')")
    public List<MaterialDTO> listarMeusMateriais(
            @AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado) {
        return materialService.listarDoProfessor(usuarioAutenticado.id());
    }

    /** Materiais recomendados para a fase atual do aluno. RF51. */
    @GetMapping("/materiais/recomendados")
    @PreAuthorize("hasRole('ALUNO')")
    public List<MaterialDTO> recomendar(
            @AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado) {
        return materialService.recomendarPara(usuarioAutenticado.id());
    }

    /** Baixa o arquivo do material e conta o download do aluno. RF41, RF55. */
    @GetMapping("/materiais/{materialId}/download")
    @PreAuthorize("hasAnyRole('ALUNO', 'PROFESSOR')")
    public ResponseEntity<InputStreamResource> baixar(
            @AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado,
            @PathVariable UUID materialId) {
        MaterialDTO material = materialService.obterParaDownload(
                materialId, usuarioAutenticado.id(), usuarioAutenticado.ehProfessor());
        InputStream conteudo = arquivoFacade.abrirConteudo(material.arquivo().id());
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + material.arquivo().nomeOriginal() + "\"")
                .contentType(MediaType.parseMediaType(material.arquivo().tipoConteudo()))
                .contentLength(material.arquivo().tamanhoBytes())
                .body(new InputStreamResource(conteudo));
    }

    /** Reproduz o video na propria plataforma, sem baixar, e conta a visualizacao. RF52, RF55. */
    @GetMapping("/materiais/{materialId}/reproducao")
    @PreAuthorize("hasAnyRole('ALUNO', 'PROFESSOR')")
    public ResponseEntity<InputStreamResource> reproduzir(
            @AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado,
            @PathVariable UUID materialId) {
        MaterialDTO material = materialService.obterParaReproducao(
                materialId, usuarioAutenticado.id(), usuarioAutenticado.ehProfessor());
        InputStream conteudo = arquivoFacade.abrirConteudo(material.arquivo().id());
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "inline; filename=\"" + material.arquivo().nomeOriginal() + "\"")
                .contentType(MediaType.parseMediaType(material.arquivo().tipoConteudo()))
                .contentLength(material.arquivo().tamanhoBytes())
                .body(new InputStreamResource(conteudo));
    }

    /** Painel do professor: total, distribuicao por fase e material mais acessado. RF54, RF55. */
    @GetMapping("/estatisticas")
    @PreAuthorize("hasRole('PROFESSOR')")
    public EstatisticasBibliotecaDTO estatisticas(
            @AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado) {
        return materialService.estatisticas(usuarioAutenticado.id());
    }

    /** Edita titulo, fase associada e tipo de um material publicado. RF56. */
    @PutMapping("/materiais/{materialId}")
    @PreAuthorize("hasRole('PROFESSOR')")
    public MaterialDTO atualizarMetadados(
            @AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado,
            @PathVariable UUID materialId,
            @RequestBody AtualizacaoMaterialRequest requisicao) {
        return materialService.atualizarMetadados(usuarioAutenticado.id(), materialId, requisicao);
    }

    /** Alterna o material entre Visivel e Oculto, sem excluir. RF53. */
    @PutMapping("/materiais/{materialId}/visibilidade")
    @PreAuthorize("hasRole('PROFESSOR')")
    public MaterialDTO alterarVisibilidade(
            @AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado,
            @PathVariable UUID materialId,
            @RequestBody VisibilidadeMaterialRequest requisicao) {
        return materialService.alterarVisibilidade(usuarioAutenticado.id(), materialId, requisicao.visivel());
    }

    /** Substitui o arquivo de um material ja publicado. RF39. */
    @PutMapping(path = "/materiais/{materialId}/arquivo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('PROFESSOR')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void substituirArquivo(
            @AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado,
            @PathVariable UUID materialId,
            @RequestParam("arquivo") MultipartFile arquivo) {
        materialService.substituirArquivo(usuarioAutenticado.id(), materialId, arquivo);
    }

    /** Exclui um material publicado. RF39. */
    @DeleteMapping("/materiais/{materialId}")
    @PreAuthorize("hasRole('PROFESSOR')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remover(
            @AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado,
            @PathVariable UUID materialId) {
        materialService.remover(usuarioAutenticado.id(), materialId);
    }
}

package br.ufpr.jornadacientifica.biblioteca.api;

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

import java.util.UUID;

@RestController
@RequestMapping("/api/biblioteca")
@PreAuthorize("hasRole('PROFESSOR')")
public class BibliotecaController {

    private final MaterialService materialService;

    public BibliotecaController(MaterialService materialService) {
        this.materialService = materialService;
    }

    /** Publica material de apoio com seus metadados. RF37, RF38. */
    @PostMapping(path = "/materiais", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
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

    /** Fases e categorias existentes para montar os filtros de Biblioteca. */
    @GetMapping("/opcoes")
    public OpcoesBibliotecaDTO listarOpcoes() {
        return materialService.listarOpcoes();
    }

    @PutMapping("/materiais/{materialId}")
    public MaterialDTO atualizarMetadados(
            @AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado,
            @PathVariable UUID materialId,
            @RequestBody AtualizacaoMaterialRequest requisicao) {
        return materialService.atualizarMetadados(usuarioAutenticado.id(), materialId, requisicao);
    }

    @PutMapping("/materiais/{materialId}/visibilidade")
    public MaterialDTO alterarVisibilidade(
            @AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado,
            @PathVariable UUID materialId,
            @RequestBody VisibilidadeMaterialRequest requisicao) {
        return materialService.alterarVisibilidade(usuarioAutenticado.id(), materialId, requisicao.visivel());
    }

    @PutMapping(path = "/materiais/{materialId}/arquivo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void substituirArquivo(
            @AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado,
            @PathVariable UUID materialId,
            @RequestParam("arquivo") MultipartFile arquivo) {
        materialService.substituirArquivo(usuarioAutenticado.id(), materialId, arquivo);
    }

    @DeleteMapping("/materiais/{materialId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remover(
            @AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado,
            @PathVariable UUID materialId) {
        materialService.remover(usuarioAutenticado.id(), materialId);
    }
}

package br.ufpr.jornadacientifica.arquivo.api;

import br.ufpr.jornadacientifica.arquivo.aplicacao.FotoDePerfil;
import br.ufpr.jornadacientifica.arquivo.aplicacao.FotoDePerfilService;
import br.ufpr.jornadacientifica.identidade.api.UsuarioAutenticado;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.time.Duration;
import java.util.UUID;

/** Foto de perfil (JC0064, RF58). Ver FotoDePerfilService para o porque de morar aqui. */
@RestController
@RequestMapping("/api/arquivos/fotos-de-perfil")
public class FotoDePerfilController {

    private final FotoDePerfilService fotoDePerfilService;

    public FotoDePerfilController(FotoDePerfilService fotoDePerfilService) {
        this.fotoDePerfilService = fotoDePerfilService;
    }

    /** Envia ou troca a propria foto (PNG ou JPEG, ate 2 MB); a anterior e apagada. RF58. */
    @PutMapping(path = "/eu", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("isAuthenticated()")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void trocar(
            @AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado,
            @RequestParam("foto") MultipartFile foto) {
        fotoDePerfilService.trocar(usuarioAutenticado.id(), foto);
    }

    /** Remove a propria foto; a tela volta a mostrar as iniciais. RF58. */
    @DeleteMapping("/eu")
    @PreAuthorize("isAuthenticated()")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remover(@AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado) {
        fotoDePerfilService.remover(usuarioAutenticado.id());
    }

    /**
     * A foto de qualquer usuario, para quem estiver logado; 404 sem foto. RF58.
     *
     * Content-Disposition "inline" (e nao "attachment", como no download de arquivo): e
     * uma imagem para mostrar, nao para salvar. Cache "private" por 5 minutos: so o
     * navegador da pessoa guarda, nenhum proxy no meio.
     */
    @GetMapping("/{usuarioId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<InputStreamResource> abrir(@PathVariable UUID usuarioId) {
        FotoDePerfil foto = fotoDePerfilService.abrir(usuarioId);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline")
                .cacheControl(CacheControl.maxAge(Duration.ofMinutes(5)).cachePrivate())
                .contentType(MediaType.parseMediaType(foto.tipoConteudo()))
                .contentLength(foto.tamanhoBytes())
                .body(new InputStreamResource(foto.conteudo()));
    }
}

package br.ufpr.jornadacientifica.jornada.api;

import br.ufpr.jornadacientifica.arquivo.ArquivoFacade;
import br.ufpr.jornadacientifica.arquivo.api.ArquivoDTO;
import br.ufpr.jornadacientifica.identidade.api.UsuarioAutenticado;
import br.ufpr.jornadacientifica.jornada.aplicacao.OrientacaoService;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@RestController
@RequestMapping("/api/professor")
public class ProfessorOrientacaoController {

    private final OrientacaoService orientacaoService;
    private final ArquivoFacade arquivoFacade;

    public ProfessorOrientacaoController(OrientacaoService orientacaoService, ArquivoFacade arquivoFacade) {
        this.orientacaoService = orientacaoService;
        this.arquivoFacade = arquivoFacade;
    }

    /**
     * Publica (ou revisa) a orientacao de uma fase, com anexo opcional. RF10, RF13.
     *
     * Recebe multipart/form-data em vez de JSON porque o anexo vem junto do texto na
     * mesma requisicao. Reenviar sem arquivo mantem o anexo que ja estava publicado.
     */
    @PutMapping(path = "/fases/{faseId}/orientacao", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('PROFESSOR')")
    public OrientacaoDTO publicarOrientacao(
            @AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado,
            @PathVariable UUID faseId,
            @RequestParam("texto") @NotBlank String texto,
            @RequestParam(value = "anexo", required = false) MultipartFile anexo) {

        UUID arquivoId = null;
        if (anexo != null && !anexo.isEmpty()) {
            ArquivoDTO arquivo = arquivoFacade.armazenar(anexo, usuarioAutenticado.id());
            arquivoId = arquivo.id();
        }

        return orientacaoService.publicarComAnexo(faseId, texto, arquivoId);
    }
}

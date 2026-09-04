package br.ufpr.jornadacientifica.arquivo.api;

import br.ufpr.jornadacientifica.arquivo.aplicacao.ArquivoService;
import br.ufpr.jornadacientifica.comum.excecao.RecursoNaoEncontradoException;
import br.ufpr.jornadacientifica.identidade.api.UsuarioAutenticado;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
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
     * Baixa o conteudo de um arquivo. RF10, RF13, RF20.
     *
     * O {@code @PreAuthorize} so garante que ha alguem logado; quem pode baixar O QUE
     * depende do arquivo, entao a checagem de verdade vem depois, em
     * ArquivoService.podeSerBaixadoPor.
     *
     * Anexo de orientacao e material de curso e qualquer autenticado baixa — foi o
     * unico caso que existiu ate a Fase 1, e por isso este endpoint era só
     * {@code isAuthenticated()}. A partir do momento em que o aluno entrega PDFs, o
     * mesmo endpoint passa a servir producao privada: sem a checagem abaixo, um aluno
     * baixaria o material de outro so trocando o UUID da URL (regra 6).
     */
    @GetMapping("/{arquivoId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<InputStreamResource> baixar(
            @AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado, @PathVariable UUID arquivoId) {

        ArquivoDTO metadado = arquivoService.obterMetadado(arquivoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Arquivo nao encontrado."));

        boolean liberado = arquivoService.podeSerBaixadoPor(
                arquivoId, usuarioAutenticado.id(), usuarioAutenticado.ehProfessor());
        if (!liberado) {
            throw new AccessDeniedException("Este arquivo nao pertence a voce.");
        }

        InputStreamResource conteudo = new InputStreamResource(arquivoService.abrirConteudo(arquivoId));

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + metadado.nomeOriginal() + "\"")
                .contentType(MediaType.parseMediaType(metadado.tipoConteudo()))
                .contentLength(metadado.tamanhoBytes())
                .body(conteudo);
    }
}

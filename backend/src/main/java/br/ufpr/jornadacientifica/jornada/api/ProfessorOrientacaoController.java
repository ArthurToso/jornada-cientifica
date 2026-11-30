package br.ufpr.jornadacientifica.jornada.api;

import br.ufpr.jornadacientifica.arquivo.ArquivoFacade;
import br.ufpr.jornadacientifica.arquivo.api.ArquivoDTO;
import br.ufpr.jornadacientifica.arquivo.dominio.OrigemArquivo;
import br.ufpr.jornadacientifica.identidade.api.UsuarioAutenticado;
import br.ufpr.jornadacientifica.jornada.aplicacao.CatalogoDeFasesService;
import br.ufpr.jornadacientifica.jornada.aplicacao.OrientacaoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/professor")
public class ProfessorOrientacaoController {

    private final OrientacaoService orientacaoService;
    private final CatalogoDeFasesService catalogoDeFasesService;
    private final ArquivoFacade arquivoFacade;

    public ProfessorOrientacaoController(
            OrientacaoService orientacaoService,
            CatalogoDeFasesService catalogoDeFasesService,
            ArquivoFacade arquivoFacade) {
        this.orientacaoService = orientacaoService;
        this.catalogoDeFasesService = catalogoDeFasesService;
        this.arquivoFacade = arquivoFacade;
    }

    /**
     * As fases do catalogo com a orientacao que o professor ja publicou em cada uma,
     * incluindo a lista de anexos. RF13.
     */
    @GetMapping("/fases")
    @PreAuthorize("hasRole('PROFESSOR')")
    public List<FaseParaProfessorDTO> listarFases() {
        return catalogoDeFasesService.listar();
    }

    /**
     * Troca o nome da fase e o das etapas dela (RF90). Qualquer professor pode: a trilha
     * e uma so para todas as turmas. O nome da medalha tem rota propria, na gamificacao.
     */
    @PutMapping("/fases/{faseId}/nomes")
    @PreAuthorize("hasRole('PROFESSOR')")
    public FaseParaProfessorDTO renomear(
            @PathVariable UUID faseId, @Valid @RequestBody NomesDaFaseRequest requisicao) {
        return catalogoDeFasesService.renomear(faseId, requisicao.nome(), requisicao.etapas());
    }

    /**
     * Troca as dicas das etapas da fase, o quadro "Dicas para esta produção" do aluno.
     * RF22, RNF14 (JC0134). Qualquer professor pode, como nos nomes: as etapas sao as
     * mesmas para todas as turmas.
     */
    @PutMapping("/fases/{faseId}/dicas")
    @PreAuthorize("hasRole('PROFESSOR')")
    public FaseParaProfessorDTO alterarDicas(
            @PathVariable UUID faseId, @Valid @RequestBody DicasDaFaseRequest requisicao) {
        return catalogoDeFasesService.alterarDicas(faseId, requisicao.etapas());
    }

    /**
     * Publica ou revisa o TEXTO da orientacao de uma fase. RF13.
     *
     * Recebe JSON, e nao multipart: desde a V8 os anexos tem endpoints proprios, entao
     * este metodo nao mexe em arquivo nenhum. Antes disso ele era multipart e reenviar
     * o texto com um arquivo novo substituia o anexo anterior — o comportamento que
     * esta fatia veio corrigir.
     */
    @PutMapping("/fases/{faseId}/orientacao")
    @PreAuthorize("hasRole('PROFESSOR')")
    public OrientacaoDTO publicarOrientacao(
            @PathVariable UUID faseId, @Valid @RequestBody NovaOrientacaoRequest requisicao) {
        return orientacaoService.publicar(faseId, requisicao.texto());
    }

    /**
     * Acrescenta um ou mais anexos a orientacao da fase. RF13.
     *
     * ACRESCENTA: os anexos que ja estavam la continuam. O parametro chega como lista
     * porque o campo de arquivo da tela aceita selecao multipla — o navegador manda
     * varias partes com o mesmo nome e o Spring as junta numa List.
     */
    @PostMapping(path = "/fases/{faseId}/orientacao/anexos", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('PROFESSOR')")
    @ResponseStatus(HttpStatus.CREATED)
    public List<ArquivoDTO> anexar(
            @AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado,
            @PathVariable UUID faseId,
            @RequestParam("anexos") List<MultipartFile> anexos) {

        for (MultipartFile enviado : anexos) {
            if (!enviado.isEmpty()) {
                ArquivoDTO arquivo = arquivoFacade.armazenar(
                        enviado, usuarioAutenticado.id(), OrigemArquivo.ANEXO_ORIENTACAO);
                orientacaoService.anexar(faseId, arquivo.id());
            }
        }
        return orientacaoService.listarAnexos(faseId);
    }

    /**
     * Exclui um anexo da orientacao. RF13.
     *
     * Apaga de verdade: tira o vinculo, remove o metadado e apaga o conteudo do disco.
     * Nao ha lixeira — a tela confirma antes de chamar.
     */
    @DeleteMapping("/fases/{faseId}/orientacao/anexos/{arquivoId}")
    @PreAuthorize("hasRole('PROFESSOR')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluirAnexo(@PathVariable UUID faseId, @PathVariable UUID arquivoId) {
        orientacaoService.removerAnexo(faseId, arquivoId);
    }
}

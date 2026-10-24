package br.ufpr.jornadacientifica.submissao.api;

import br.ufpr.jornadacientifica.arquivo.ArquivoFacade;
import br.ufpr.jornadacientifica.arquivo.api.ArquivoDTO;
import br.ufpr.jornadacientifica.arquivo.dominio.OrigemArquivo;
import br.ufpr.jornadacientifica.identidade.api.UsuarioAutenticado;
import br.ufpr.jornadacientifica.jornada.JornadaFacade;
import br.ufpr.jornadacientifica.jornada.api.JornadaDTO;
import br.ufpr.jornadacientifica.submissao.aplicacao.HistoricoSubmissaoService;
import br.ufpr.jornadacientifica.submissao.aplicacao.SubmissaoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

/**
 * Producao escrita do aluno numa etapa.
 *
 * O caminho comeca com /api/jornada porque e assim que o aluno enxerga o recurso (a
 * submissao vive dentro da etapa da jornada dele), mas o codigo mora no modulo
 * {@code submissao}, dono da entidade. Prefixo de URL e organizacao de modulo sao
 * coisas diferentes.
 *
 * A jornada NUNCA vem da requisicao: e sempre derivada do usuario autenticado, entao
 * um aluno nao tem como pedir nem gravar na jornada de outro.
 */
@RestController
@RequestMapping("/api/jornada/etapas")
public class SubmissaoController {

    private final SubmissaoService submissaoService;
    private final HistoricoSubmissaoService historicoSubmissaoService;
    private final JornadaFacade jornadaFacade;
    private final ArquivoFacade arquivoFacade;

    public SubmissaoController(
            SubmissaoService submissaoService,
            HistoricoSubmissaoService historicoSubmissaoService,
            JornadaFacade jornadaFacade,
            ArquivoFacade arquivoFacade) {
        this.submissaoService = submissaoService;
        this.historicoSubmissaoService = historicoSubmissaoService;
        this.jornadaFacade = jornadaFacade;
        this.arquivoFacade = arquivoFacade;
    }

    /**
     * Historico completo das submissoes do aluno nesta etapa, da mais recente para a
     * mais antiga, com o feedback de cada uma e marcando qual e o valor do momento.
     */
    @GetMapping("/{etapaId}/submissoes")
    @PreAuthorize("hasRole('ALUNO')")
    public List<SubmissaoNoHistoricoDTO> listarHistorico(
            @AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado, @PathVariable UUID etapaId) {
        JornadaDTO jornada = jornadaFacade.obterOuIniciarJornada(usuarioAutenticado.id());
        return historicoSubmissaoService.listar(jornada.id(), etapaId);
    }

    /**
     * Submete uma nova producao do aluno para avaliacao do professor, que e avisado no
     * sino. RF24, RF80.
     *
     * Sempre cria uma nova versao — nunca sobrescreve a anterior — e leva a etapa para
     * EM_ANALISE, inclusive quando ela ja estava APROVADA.
     */
    @PostMapping("/{etapaId}/submissoes")
    @PreAuthorize("hasRole('ALUNO')")
    @ResponseStatus(HttpStatus.CREATED)
    public SubmissaoDTO submeter(
            @AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado,
            @PathVariable UUID etapaId,
            @Valid @RequestBody NovaSubmissaoRequest requisicao) {
        JornadaDTO jornada = jornadaFacade.obterOuIniciarJornada(usuarioAutenticado.id());
        return submissaoService.registrarSubmissao(
                jornada.id(), etapaId, usuarioAutenticado.id(), requisicao.conteudo());
    }

    /**
     * Sobe UM arquivo da producao do aluno e devolve o metadado dele. RF88.
     *
     * Um arquivo por requisicao, de proposito: o teto da RNF06 e 50MB por arquivo, e
     * mandar os tres de uma vez obrigaria o servidor a bufferizar 150MB e faria um erro
     * no terceiro perder os tres. A tela sobe um a um e mostra progresso por arquivo.
     *
     * O arquivo ainda NAO pertence a nenhuma submissao neste ponto — ele so vira
     * producao entregue quando o aluno chamar submeterArquivos() com o id devolvido
     * aqui. Limitacao conhecida e aceita: se o aluno desistir no meio, o arquivo fica
     * orfao em arq_arquivo. Nao ha faxina automatica; a alternativa (subir tudo junto
     * com a submissao) custaria os 150MB de buffer acima.
     */
    @PostMapping(path = "/{etapaId}/arquivos", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('ALUNO')")
    @ResponseStatus(HttpStatus.CREATED)
    public ArquivoDTO subirArquivo(
            @AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado,
            @PathVariable UUID etapaId,
            @RequestParam("arquivo") MultipartFile arquivo) {
        return arquivoFacade.armazenar(arquivo, usuarioAutenticado.id(), OrigemArquivo.PRODUCAO_ALUNO);
    }

    /**
     * Submete os arquivos de referencia do aluno para avaliacao do professor, que e
     * avisado no sino. RF24, RF80, RF88.
     *
     * Mesma regra do envio de texto: sempre cria uma nova versao — nunca sobrescreve a
     * anterior — e leva a etapa para EM_ANALISE, inclusive quando ela ja estava APROVADA.
     */
    @PostMapping("/{etapaId}/submissoes/arquivos")
    @PreAuthorize("hasRole('ALUNO')")
    @ResponseStatus(HttpStatus.CREATED)
    public SubmissaoDTO submeterArquivos(
            @AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado,
            @PathVariable UUID etapaId,
            @Valid @RequestBody NovaSubmissaoDeArquivosRequest requisicao) {
        JornadaDTO jornada = jornadaFacade.obterOuIniciarJornada(usuarioAutenticado.id());
        return submissaoService.registrarSubmissaoDeArquivos(
                jornada.id(), etapaId, usuarioAutenticado.id(), requisicao.arquivoIds());
    }
}

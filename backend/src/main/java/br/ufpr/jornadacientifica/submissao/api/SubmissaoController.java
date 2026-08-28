package br.ufpr.jornadacientifica.submissao.api;

import br.ufpr.jornadacientifica.identidade.api.UsuarioAutenticado;
import br.ufpr.jornadacientifica.jornada.JornadaFacade;
import br.ufpr.jornadacientifica.jornada.api.JornadaDTO;
import br.ufpr.jornadacientifica.submissao.aplicacao.HistoricoSubmissaoService;
import br.ufpr.jornadacientifica.submissao.aplicacao.SubmissaoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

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

    public SubmissaoController(
            SubmissaoService submissaoService,
            HistoricoSubmissaoService historicoSubmissaoService,
            JornadaFacade jornadaFacade) {
        this.submissaoService = submissaoService;
        this.historicoSubmissaoService = historicoSubmissaoService;
        this.jornadaFacade = jornadaFacade;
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
     * Submete uma nova producao do aluno para avaliacao do professor. RF24.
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
}

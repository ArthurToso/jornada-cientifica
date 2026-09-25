package br.ufpr.jornadacientifica.submissao.api;

import br.ufpr.jornadacientifica.identidade.api.UsuarioAutenticado;
import br.ufpr.jornadacientifica.submissao.aplicacao.AvaliacaoService;
import br.ufpr.jornadacientifica.submissao.aplicacao.FeedbackService;
import br.ufpr.jornadacientifica.submissao.dominio.Decisao;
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

/** Fila de avaliacao do professor. */
@RestController
@RequestMapping("/api/avaliacao")
public class AvaliacaoController {

    private final AvaliacaoService avaliacaoService;
    private final FeedbackService feedbackService;

    public AvaliacaoController(AvaliacaoService avaliacaoService, FeedbackService feedbackService) {
        this.avaliacaoService = avaliacaoService;
        this.feedbackService = feedbackService;
    }

    /**
     * Submissoes aguardando parecer, as que esperam ha mais tempo primeiro, com o nome
     * do aluno e o tempo de espera. RF26.
     *
     * So os alunos das turmas deste professor (regra 6). O professorId nao vem da URL:
     * sai do principal autenticado, pelo mesmo motivo de listarAvaliadas.
     */
    @GetMapping("/pendentes")
    @PreAuthorize("hasRole('PROFESSOR')")
    public List<PendenteDeAvaliacaoDTO> listarPendentes(
            @AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado) {
        return avaliacaoService.listarPendentes(usuarioAutenticado.id());
    }

    /**
     * Pareceres que o professor autenticado ja registrou, do mais recente para o mais
     * antigo — a contrapartida da fila de pendentes. RF26.
     *
     * O professorId nao vem da URL: sai do principal autenticado, para um professor
     * nao conseguir listar as avaliacoes de outro trocando um id na requisicao.
     */
    @GetMapping("/avaliadas")
    @PreAuthorize("hasRole('PROFESSOR')")
    public List<AvaliacaoRealizadaDTO> listarAvaliadas(
            @AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado) {
        return avaliacaoService.listarAvaliadasPor(usuarioAutenticado.id());
    }

    /**
     * Uma submissao especifica com todo o historico do aluno naquela etapa, para o
     * professor avaliar a evolucao e nao so a tentativa isolada. RF27.
     *
     * O {@code @PreAuthorize} garante o papel; que o aluno seja de uma turma DESTE
     * professor e checado no service, porque o id da submissao vem na URL.
     */
    @GetMapping("/submissoes/{submissaoId}")
    @PreAuthorize("hasRole('PROFESSOR')")
    public DetalheAvaliacaoDTO obterDetalhe(
            @AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado, @PathVariable UUID submissaoId) {
        return avaliacaoService.obterDetalhe(submissaoId, usuarioAutenticado.id());
    }

    /**
     * Registra o parecer do professor sobre a submissao: aprova ou pede revisao, e move
     * o estado da etapa, e o aluno e avisado no sino. RF27, RF28, RF29.
     *
     * A avaliacao publica eventos de dominio consumidos por quem quiser reagir a ela (o
     * XP, o aviso ao aluno) — este modulo nao conhece nenhum consumidor.
     */
    @PostMapping("/submissoes/{submissaoId}/feedback")
    @PreAuthorize("hasRole('PROFESSOR')")
    @ResponseStatus(HttpStatus.CREATED)
    public FeedbackDTO avaliar(
            @AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado,
            @PathVariable UUID submissaoId,
            @Valid @RequestBody NovoFeedbackRequest requisicao) {
        Decisao decisao = converter(requisicao.decisao());
        return feedbackService.avaliar(
                submissaoId, usuarioAutenticado.id(), decisao, requisicao.comentario());
    }

    private Decisao converter(NovoFeedbackRequest.DecisaoRequest decisaoRecebida) {
        if (decisaoRecebida == NovoFeedbackRequest.DecisaoRequest.APROVADO) {
            return Decisao.APROVADO;
        }
        return Decisao.REVISAO_NECESSARIA;
    }
}

package br.ufpr.jornadacientifica.notificacao.api;

import br.ufpr.jornadacientifica.identidade.api.UsuarioAutenticado;
import br.ufpr.jornadacientifica.notificacao.aplicacao.NotificacaoService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * O sino, para aluno e professor.
 *
 * Nenhum endpoint recebe o id do destinatario: ele sai sempre do token. Um usuario so
 * consegue listar, contar e marcar as proprias notificacoes — nao ha o que falsificar
 * na requisicao (regra 6).
 */
@RestController
@RequestMapping("/api/notificacoes")
@PreAuthorize("hasAnyRole('ALUNO', 'PROFESSOR')")
public class NotificacaoController {

    private final NotificacaoService notificacaoService;

    public NotificacaoController(NotificacaoService notificacaoService) {
        this.notificacaoService = notificacaoService;
    }

    /** Notificacoes do usuario, mais recentes primeiro, uma pagina por vez. RF79. */
    @GetMapping
    public PaginaDeNotificacoesDTO listar(
            @AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "10") int tamanho) {
        return notificacaoService.listar(usuarioAutenticado.id(), pagina, tamanho);
    }

    /** Quantas ainda nao foram lidas: o contador do sino. RF79. */
    @GetMapping("/nao-lidas")
    public ContagemDeNaoLidasDTO contarNaoLidas(@AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado) {
        return notificacaoService.contarNaoLidas(usuarioAutenticado.id());
    }

    /** Marca uma notificacao como lida, quando o usuario clica nela. RF79. */
    @PostMapping("/{notificacaoId}/lida")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void marcarComoLida(
            @AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado, @PathVariable UUID notificacaoId) {
        notificacaoService.marcarComoLida(usuarioAutenticado.id(), notificacaoId);
    }

    /** Marca todas as notificacoes do usuario como lidas. RF79. */
    @PostMapping("/lidas")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void marcarTodasComoLidas(@AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado) {
        notificacaoService.marcarTodasComoLidas(usuarioAutenticado.id());
    }
}

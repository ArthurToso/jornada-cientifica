package br.ufpr.jornadacientifica.jornada.api;

import br.ufpr.jornadacientifica.identidade.api.UsuarioAutenticado;
import br.ufpr.jornadacientifica.jornada.aplicacao.TrilhaService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * Visao do aluno sobre a propria jornada.
 *
 * Nao existe endpoint que receba um alunoId ou jornadaId por parametro: a jornada e
 * sempre derivada do usuario autenticado no token. E por construcao que um aluno nao
 * consegue pedir a jornada de outro — nao ha o que falsificar na requisicao.
 */
@RestController
@RequestMapping("/api/jornada")
public class JornadaController {

    private final TrilhaService trilhaService;

    public JornadaController(TrilhaService trilhaService) {
        this.trilhaService = trilhaService;
    }

    /**
     * Trilha do aluno: as 5 fases com estado e progresso, indicando quais estao
     * desbloqueadas e qual delas o aluno retoma agora. RF09, RF11, RF12.
     */
    @GetMapping
    @PreAuthorize("hasRole('ALUNO')")
    public TrilhaDTO obterTrilha(@AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado) {
        return trilhaService.obterTrilha(usuarioAutenticado.id());
    }

    /**
     * Detalhe de uma fase: orientacao do professor com anexo, etapas em ordem, estado e
     * liberacao de cada etapa, qual delas e a atual, e progresso do aluno. Fase ainda
     * bloqueada nao entrega conteudo nenhum (409 FASE_BLOQUEADA).
     * RF10, RF12, RF13, RF25.
     */
    @GetMapping("/fases/{faseId}")
    @PreAuthorize("hasRole('ALUNO')")
    public DetalheFaseDTO obterDetalheDaFase(
            @AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado, @PathVariable UUID faseId) {
        return trilhaService.obterDetalheDaFase(usuarioAutenticado.id(), faseId);
    }
}

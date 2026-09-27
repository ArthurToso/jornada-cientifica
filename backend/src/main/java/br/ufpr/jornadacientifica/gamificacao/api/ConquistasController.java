package br.ufpr.jornadacientifica.gamificacao.api;

import br.ufpr.jornadacientifica.gamificacao.aplicacao.ConquistasService;
import br.ufpr.jornadacientifica.identidade.api.UsuarioAutenticado;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Visao do aluno sobre as proprias conquistas.
 *
 * Como em JornadaController, nenhum endpoint recebe alunoId ou jornadaId por
 * parametro: a jornada sai sempre do usuario autenticado no token, entao um aluno nao
 * consegue pedir as conquistas de outro — nao ha o que falsificar na requisicao.
 */
@RestController
@RequestMapping("/api/gamificacao")
public class ConquistasController {

    private final ConquistasService conquistasService;

    public ConquistasController(ConquistasService conquistasService) {
        this.conquistasService = conquistasService;
    }

    /**
     * XP total, nivel atual com a barra de progresso para o proximo, e emblemas obtidos
     * e bloqueados. RF06, RF07, RF35.
     */
    @GetMapping("/conquistas")
    @PreAuthorize("hasRole('ALUNO')")
    public ConquistasDTO obterConquistas(@AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado) {
        return conquistasService.obterConquistas(usuarioAutenticado.id());
    }
}

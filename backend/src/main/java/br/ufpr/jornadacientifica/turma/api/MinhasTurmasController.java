package br.ufpr.jornadacientifica.turma.api;

import br.ufpr.jornadacientifica.identidade.api.UsuarioAutenticado;
import br.ufpr.jornadacientifica.turma.aplicacao.TurmaService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Visao do aluno sobre as proprias turmas.
 *
 * Nao existe endpoint que receba um alunoId por parametro: a matricula e sempre
 * derivada do usuario autenticado no token — mesmo desenho de JornadaController.
 */
@RestController
@RequestMapping("/api/aluno/turmas")
public class MinhasTurmasController {

    private final TurmaService turmaService;

    public MinhasTurmasController(TurmaService turmaService) {
        this.turmaService = turmaService;
    }

    /**
     * As turmas em que o aluno esta matriculado hoje. RF87.
     *
     * Lista vazia quer dizer "sem turma", e esse aluno ainda nao tem jornada: os
     * endpoints de /api/jornada respondem 409 ate um professor matricula-lo.
     */
    @GetMapping
    @PreAuthorize("hasRole('ALUNO')")
    public List<TurmaDoAlunoDTO> listarMinhasTurmas(@AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado) {
        return turmaService.listarDoAluno(usuarioAutenticado.id());
    }
}

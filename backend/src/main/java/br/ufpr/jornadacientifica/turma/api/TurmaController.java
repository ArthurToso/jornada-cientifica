package br.ufpr.jornadacientifica.turma.api;

import br.ufpr.jornadacientifica.identidade.api.UsuarioAutenticado;
import br.ufpr.jornadacientifica.turma.aplicacao.MatriculaService;
import br.ufpr.jornadacientifica.turma.aplicacao.TurmaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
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
 * Gestao das turmas do professor.
 *
 * O {@code @PreAuthorize} garante o papel; quem e o DONO de cada turma e checado
 * depois, em TurmaService.carregarTurmaDoProfessor. Os dois sao necessarios: sem o
 * segundo, um professor gerenciaria a turma de outro so trocando o UUID da URL
 * (regra 6).
 */
@RestController
@RequestMapping("/api/professor/turmas")
public class TurmaController {

    private final TurmaService turmaService;
    private final MatriculaService matriculaService;

    public TurmaController(TurmaService turmaService, MatriculaService matriculaService) {
        this.turmaService = turmaService;
        this.matriculaService = matriculaService;
    }

    /** Cria uma turma para o professor autenticado. RF03. */
    @PostMapping
    @PreAuthorize("hasRole('PROFESSOR')")
    @ResponseStatus(HttpStatus.CREATED)
    public TurmaDTO criar(
            @AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado,
            @Valid @RequestBody NovaTurmaRequest requisicao) {
        return turmaService.criar(
                usuarioAutenticado.id(), requisicao.nome(), requisicao.codigo(), requisicao.periodo());
    }

    /** As turmas deste professor, da mais recente para a mais antiga. RF03. */
    @GetMapping
    @PreAuthorize("hasRole('PROFESSOR')")
    public List<TurmaDTO> listarMinhasTurmas(@AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado) {
        return turmaService.listarDoProfessor(usuarioAutenticado.id());
    }

    /** Uma turma com a lista de alunos matriculados. RF03. */
    @GetMapping("/{turmaId}")
    @PreAuthorize("hasRole('PROFESSOR')")
    public DetalheTurmaDTO obterDetalhe(
            @AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado, @PathVariable UUID turmaId) {
        return turmaService.obterDetalhe(turmaId, usuarioAutenticado.id());
    }

    /**
     * Alunos cadastrados que nao estao em turma nenhuma, para o professor matricular
     * com um clique. RF75.
     *
     * A rota literal convive com {@code GET /{turmaId}}: o Spring escolhe o padrao
     * mais especifico, entao "alunos-sem-turma" nunca e lido como um UUID.
     */
    @GetMapping("/alunos-sem-turma")
    @PreAuthorize("hasRole('PROFESSOR')")
    public List<AlunoSemTurmaDTO> listarAlunosSemTurma() {
        return matriculaService.listarAlunosSemTurma();
    }

    /** Matricula na turma um aluno escolhido na lista de alunos sem turma. RF03, RF75. */
    @PostMapping("/{turmaId}/matriculas")
    @PreAuthorize("hasRole('PROFESSOR')")
    @ResponseStatus(HttpStatus.CREATED)
    public MatriculaDTO matricular(
            @AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado,
            @PathVariable UUID turmaId,
            @Valid @RequestBody NovaMatriculaRequest requisicao) {
        return matriculaService.matricular(turmaId, usuarioAutenticado.id(), requisicao.alunoId());
    }

    /**
     * Desmatricula um aluno. RF03.
     *
     * DELETE na rota, mas NAO apaga linha nenhuma: a matricula vira INATIVA e fica no
     * historico. O verbo descreve o que o professor faz com o vinculo, nao o que o
     * banco faz com a linha.
     */
    @DeleteMapping("/{turmaId}/matriculas/{alunoId}")
    @PreAuthorize("hasRole('PROFESSOR')")
    public MatriculaDTO desmatricular(
            @AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado,
            @PathVariable UUID turmaId,
            @PathVariable UUID alunoId) {
        return matriculaService.desmatricular(turmaId, usuarioAutenticado.id(), alunoId);
    }
}

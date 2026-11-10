package br.ufpr.jornadacientifica.gamificacao.api;

import br.ufpr.jornadacientifica.gamificacao.aplicacao.FraseDaJornadaService;
import br.ufpr.jornadacientifica.identidade.api.UsuarioAutenticado;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/**
 * Frase da jornada (RF89, ADR-016): o professor cadastra, o aluno ve o que ja ganhou.
 *
 * Sem @RequestMapping na classe porque as rotas do professor ficam sob /api/professor,
 * como as dos beneficios, e a do aluno sob /api/gamificacao, como as conquistas. Por isso
 * o @PreAuthorize esta em cada metodo, e nao na classe.
 */
@RestController
public class FraseDaJornadaController {

    private final FraseDaJornadaService fraseDaJornadaService;

    public FraseDaJornadaController(FraseDaJornadaService fraseDaJornadaService) {
        this.fraseDaJornadaService = fraseDaJornadaService;
    }

    /** As fases na ordem, cada uma com o trecho dela (ou nulo). RF89. */
    @GetMapping("/api/professor/frase")
    @PreAuthorize("hasRole('PROFESSOR')")
    public List<TrechoDaFraseDTO> listarParaProfessor() {
        return fraseDaJornadaService.listarParaProfessor();
    }

    /** Cria ou troca o trecho da fase. Qualquer professor pode. RF89. */
    @PutMapping("/api/professor/frase/fases/{faseId}")
    @PreAuthorize("hasRole('PROFESSOR')")
    public TrechoDaFraseDTO salvar(@PathVariable UUID faseId, @Valid @RequestBody TrechoDaFraseRequest requisicao) {
        return fraseDaJornadaService.salvar(faseId, requisicao.texto());
    }

    /** Deixa a fase sem trecho. RF89. */
    @DeleteMapping("/api/professor/frase/fases/{faseId}")
    @PreAuthorize("hasRole('PROFESSOR')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remover(@PathVariable UUID faseId) {
        fraseDaJornadaService.remover(faseId);
    }

    /**
     * As posicoes da frase do aluno, com o texto so nas fases que ele ja concluiu. RF89.
     * O aluno vem do token, nunca da requisicao (regra 6).
     */
    @GetMapping("/api/gamificacao/frase")
    @PreAuthorize("hasRole('ALUNO')")
    public List<PosicaoDaFraseDTO> obterDoAluno(@AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado) {
        return fraseDaJornadaService.obterDoAluno(usuarioAutenticado.id());
    }
}

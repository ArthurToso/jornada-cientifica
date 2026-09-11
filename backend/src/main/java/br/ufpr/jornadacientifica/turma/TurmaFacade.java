package br.ufpr.jornadacientifica.turma;

import br.ufpr.jornadacientifica.turma.aplicacao.MatriculaService;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

/**
 * Unico ponto de entrada do modulo {@code turma} para os demais modulos.
 *
 * Expoe SO respostas de vinculo — booleano e lista de UUID. Nenhum DTO de turma sai
 * por aqui, porque nenhum outro modulo precisa saber o nome ou o codigo da turma:
 * precisa saber se o professor pode ou nao. Expor menos hoje custa menos que tirar
 * depois.
 *
 * Quem consome:
 *   submissao — VerificacaoVinculoProfessorAluno (avaliar) e AvaliacaoService (fila)
 *   arquivo   — ArquivoService, para o download de producao de aluno (ADR-003, 3.b)
 *   jornada   — JornadaService, que so cria jornada para aluno com turma
 *
 * ARMADILHA DE FRONTEIRA: este modulo depende so de {@code identidade}, e nenhum
 * outro. Se algum dia ele importar {@code arquivo}, {@code submissao} ou
 * {@code jornada}, o grafo de beans fecha um ciclo e o Spring recusa subir a
 * aplicacao — exatamente o caso descrito no ADR-003, 3.a. O ADR-006 registra a
 * direcao, e TurmaSemDependenciasTest faz a checagem.
 */
@Component
public class TurmaFacade {

    private final MatriculaService matriculaService;

    public TurmaFacade(MatriculaService matriculaService) {
        this.matriculaService = matriculaService;
    }

    /**
     * O aluno tem matricula ATIVA em alguma turma deste professor? E a regra 6 do
     * CLAUDE.md em forma de pergunta.
     */
    public boolean professorEnsinaAluno(UUID professorId, UUID alunoId) {
        return matriculaService.professorEnsinaAluno(professorId, alunoId);
    }

    /** Ids dos alunos com matricula ATIVA nas turmas deste professor. */
    public List<UUID> listarAlunosDoProfessor(UUID professorId) {
        return matriculaService.listarAlunosDoProfessor(professorId);
    }

    /** O aluno esta matriculado em alguma turma hoje? */
    public boolean alunoTemTurmaAtiva(UUID alunoId) {
        return matriculaService.alunoTemTurmaAtiva(alunoId);
    }
}

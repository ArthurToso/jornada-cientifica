package br.ufpr.jornadacientifica.turma.infra;

import br.ufpr.jornadacientifica.turma.dominio.EstadoMatricula;
import br.ufpr.jornadacientifica.turma.dominio.Matricula;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MatriculaRepository extends JpaRepository<Matricula, UUID> {

    /**
     * A matricula ativa do aluno, se houver. Devolve Optional e nao List porque o
     * indice unico parcial da V14 garante que existe no maximo uma.
     */
    Optional<Matricula> findByAlunoIdAndEstado(UUID alunoId, EstadoMatricula estado);

    Optional<Matricula> findByTurmaIdAndAlunoId(UUID turmaId, UUID alunoId);

    List<Matricula> findByTurmaIdAndEstado(UUID turmaId, EstadoMatricula estado);

    /**
     * Matriculas ativas de varias turmas de uma vez — usado para montar a lista de
     * alunos de um professor sem uma consulta por turma.
     */
    List<Matricula> findByTurmaIdInAndEstado(List<UUID> turmaIds, EstadoMatricula estado);

    /** Todas as matriculas ativas do sistema — usado para saber quem esta sem turma. */
    List<Matricula> findByEstado(EstadoMatricula estado);
}

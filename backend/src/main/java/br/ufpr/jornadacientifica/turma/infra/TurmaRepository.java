package br.ufpr.jornadacientifica.turma.infra;

import br.ufpr.jornadacientifica.turma.dominio.Turma;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TurmaRepository extends JpaRepository<Turma, UUID> {

    List<Turma> findByProfessorIdOrderByCriadaEmDesc(UUID professorId);

    Optional<Turma> findByCodigo(String codigo);

    boolean existsByCodigo(String codigo);
}

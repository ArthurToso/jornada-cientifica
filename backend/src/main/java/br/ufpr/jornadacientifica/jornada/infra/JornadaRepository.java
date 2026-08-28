package br.ufpr.jornadacientifica.jornada.infra;

import br.ufpr.jornadacientifica.jornada.dominio.Jornada;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface JornadaRepository extends JpaRepository<Jornada, UUID> {

    Optional<Jornada> findByAlunoId(UUID alunoId);
}

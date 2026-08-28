package br.ufpr.jornadacientifica.jornada.infra;

import br.ufpr.jornadacientifica.jornada.dominio.Fase;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface FaseRepository extends JpaRepository<Fase, UUID> {

    Optional<Fase> findByOrdem(int ordem);
}

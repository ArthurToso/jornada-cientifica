package br.ufpr.jornadacientifica.jornada.infra;

import br.ufpr.jornadacientifica.jornada.dominio.ProgressoEtapa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ProgressoEtapaRepository extends JpaRepository<ProgressoEtapa, UUID> {

    Optional<ProgressoEtapa> findByJornadaIdAndEtapaId(UUID jornadaId, UUID etapaId);
}

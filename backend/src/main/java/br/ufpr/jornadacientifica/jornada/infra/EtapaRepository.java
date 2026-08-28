package br.ufpr.jornadacientifica.jornada.infra;

import br.ufpr.jornadacientifica.jornada.dominio.Etapa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface EtapaRepository extends JpaRepository<Etapa, UUID> {

    List<Etapa> findByFaseIdOrderByOrdem(UUID faseId);
}

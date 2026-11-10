package br.ufpr.jornadacientifica.gamificacao.infra;

import br.ufpr.jornadacientifica.gamificacao.dominio.TrechoDaFrase;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface TrechoDaFraseRepository extends JpaRepository<TrechoDaFrase, UUID> {

    Optional<TrechoDaFrase> findByFaseId(UUID faseId);
}

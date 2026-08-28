package br.ufpr.jornadacientifica.jornada.infra;

import br.ufpr.jornadacientifica.jornada.dominio.Orientacao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface OrientacaoRepository extends JpaRepository<Orientacao, UUID> {

    Optional<Orientacao> findByFaseId(UUID faseId);
}

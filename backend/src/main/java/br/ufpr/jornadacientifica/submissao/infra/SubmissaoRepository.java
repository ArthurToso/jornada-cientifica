package br.ufpr.jornadacientifica.submissao.infra;

import br.ufpr.jornadacientifica.submissao.dominio.Submissao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SubmissaoRepository extends JpaRepository<Submissao, UUID> {

    Optional<Submissao> findTopByJornadaIdAndEtapaIdOrderByNumeroVersaoDesc(UUID jornadaId, UUID etapaId);

    List<Submissao> findByJornadaIdAndEtapaIdOrderByNumeroVersaoDesc(UUID jornadaId, UUID etapaId);
}

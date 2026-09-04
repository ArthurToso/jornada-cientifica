package br.ufpr.jornadacientifica.gamificacao.infra;

import br.ufpr.jornadacientifica.gamificacao.dominio.Emblema;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EmblemaRepository extends JpaRepository<Emblema, UUID> {

    Optional<Emblema> findByCriterioFaseOrdem(int criterioFaseOrdem);

    List<Emblema> findAllByOrderByOrdemExibicao();
}

package br.ufpr.jornadacientifica.gamificacao.infra;

import br.ufpr.jornadacientifica.gamificacao.dominio.EmblemaConquistado;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface EmblemaConquistadoRepository extends JpaRepository<EmblemaConquistado, UUID> {

    /** Impede conceder o mesmo emblema duas vezes quando a fase e reaprovada. */
    boolean existsByJornadaIdAndEmblemaId(UUID jornadaId, UUID emblemaId);

    List<EmblemaConquistado> findByJornadaId(UUID jornadaId);
}

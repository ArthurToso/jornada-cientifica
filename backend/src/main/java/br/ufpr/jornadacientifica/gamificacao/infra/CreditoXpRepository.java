package br.ufpr.jornadacientifica.gamificacao.infra;

import br.ufpr.jornadacientifica.gamificacao.dominio.CreditoXp;
import br.ufpr.jornadacientifica.gamificacao.dominio.OrigemDoXp;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CreditoXpRepository extends JpaRepository<CreditoXp, UUID> {

    /**
     * A consulta que sustenta a regra critica: se ja existe credito para esta origem,
     * a reaprovacao nao concede XP de novo.
     */
    boolean existsByJornadaIdAndOrigemAndOrigemId(UUID jornadaId, OrigemDoXp origem, UUID origemId);

    List<CreditoXp> findByJornadaIdOrderByConcedidoEmDesc(UUID jornadaId);
}

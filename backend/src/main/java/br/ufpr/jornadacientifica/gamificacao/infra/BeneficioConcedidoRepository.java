package br.ufpr.jornadacientifica.gamificacao.infra;

import br.ufpr.jornadacientifica.gamificacao.dominio.BeneficioConcedido;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface BeneficioConcedidoRepository extends JpaRepository<BeneficioConcedido, UUID> {

    boolean existsByBeneficioIdAndAlunoId(UUID beneficioId, UUID alunoId);

    long countByBeneficioId(UUID beneficioId);

    List<BeneficioConcedido> findByAlunoIdOrderByConcedidoEmAsc(UUID alunoId);

    /** Quem recebeu este beneficio, na ordem em que recebeu (JC0082). */
    List<BeneficioConcedido> findByBeneficioIdOrderByConcedidoEmAsc(UUID beneficioId);
}

package br.ufpr.jornadacientifica.gamificacao.infra;

import br.ufpr.jornadacientifica.gamificacao.dominio.RegistroDeUso;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface RegistroDeUsoRepository extends JpaRepository<RegistroDeUso, UUID> {

    List<RegistroDeUso> findByConcessaoIdOrderByRegistradoEmAsc(UUID concessaoId);
}

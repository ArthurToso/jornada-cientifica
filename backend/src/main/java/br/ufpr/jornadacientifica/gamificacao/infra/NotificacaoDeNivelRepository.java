package br.ufpr.jornadacientifica.gamificacao.infra;

import br.ufpr.jornadacientifica.gamificacao.dominio.NotificacaoDeNivel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface NotificacaoDeNivelRepository extends JpaRepository<NotificacaoDeNivel, UUID> {

    boolean existsByJornadaIdAndNivelNumero(UUID jornadaId, int nivelNumero);

    List<NotificacaoDeNivel> findByJornadaIdOrderByCriadaEmDesc(UUID jornadaId);
}

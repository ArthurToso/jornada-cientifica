package br.ufpr.jornadacientifica.gamificacao.infra;

import br.ufpr.jornadacientifica.gamificacao.dominio.Nivel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface NivelRepository extends JpaRepository<Nivel, UUID> {

    List<Nivel> findAllByOrderByNumero();
}

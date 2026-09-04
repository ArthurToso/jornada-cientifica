package br.ufpr.jornadacientifica.gamificacao.infra;

import br.ufpr.jornadacientifica.gamificacao.dominio.Pontuacao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface PontuacaoRepository extends JpaRepository<Pontuacao, UUID> {

    Optional<Pontuacao> findByJornadaId(UUID jornadaId);
}

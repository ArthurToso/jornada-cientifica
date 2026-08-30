package br.ufpr.jornadacientifica.jornada.infra;

import br.ufpr.jornadacientifica.jornada.dominio.AnexoDaOrientacao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AnexoDaOrientacaoRepository extends JpaRepository<AnexoDaOrientacao, UUID> {

    List<AnexoDaOrientacao> findByOrientacaoIdOrderByOrdem(UUID orientacaoId);

    Optional<AnexoDaOrientacao> findByOrientacaoIdAndArquivoId(UUID orientacaoId, UUID arquivoId);

    /** Maior `ordem` ja usada nesta orientacao, para o proximo anexo entrar no fim. */
    Optional<AnexoDaOrientacao> findTopByOrientacaoIdOrderByOrdemDesc(UUID orientacaoId);
}

package br.ufpr.jornadacientifica.submissao.infra;

import br.ufpr.jornadacientifica.submissao.dominio.Decisao;
import br.ufpr.jornadacientifica.submissao.dominio.Submissao;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SubmissaoRepository extends JpaRepository<Submissao, UUID> {

    Optional<Submissao> findTopByJornadaIdAndEtapaIdOrderByNumeroVersaoDesc(UUID jornadaId, UUID etapaId);

    List<Submissao> findByJornadaIdAndEtapaIdOrderByNumeroVersaoDesc(UUID jornadaId, UUID etapaId);

    /**
     * Submissoes de uma etapa que receberam a decisao informada, da mais recente para
     * a mais antiga. JPQL explicito porque o filtro atravessa duas entidades (Submissao
     * e Feedback) — nao da pra expressar isso com query derivada do nome do metodo.
     * Chamado com Decisao.APROVADO e Limit.of(1) pelo "valor do momento".
     */
    @Query("""
            SELECT s FROM Submissao s
            WHERE s.jornadaId = :jornadaId
              AND s.etapaId = :etapaId
              AND EXISTS (
                  SELECT f FROM Feedback f
                  WHERE f.submissaoId = s.id AND f.decisao = :decisao
              )
            ORDER BY s.numeroVersao DESC
            """)
    List<Submissao> buscarComDecisaoMaisRecentesPrimeiro(
            @Param("jornadaId") UUID jornadaId,
            @Param("etapaId") UUID etapaId,
            @Param("decisao") Decisao decisao,
            Limit limite);
}

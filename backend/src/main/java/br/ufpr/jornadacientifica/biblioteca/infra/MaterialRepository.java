package br.ufpr.jornadacientifica.biblioteca.infra;

import br.ufpr.jornadacientifica.biblioteca.dominio.Material;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MaterialRepository extends JpaRepository<Material, UUID> {

    List<String> findDistinctCategoriaByCategoriaIsNotNullOrderByCategoriaAsc();

    List<Material> findAllByProfessorIdOrderByPublicadoEmDesc(UUID professorId);

    @Query("""
            select m from Material m
            where m.visivel = true
              and (:termo is null or lower(m.titulo) like lower(concat('%', :termo, '%'))
                   or lower(m.descricao) like lower(concat('%', :termo, '%')))
              and (:faseId is null or m.faseId = :faseId)
              and (:categoria is null or m.categoria = :categoria)
            order by m.publicadoEm desc
            """)
    List<Material> buscarVisiveis(
            @Param("termo") String termo, @Param("faseId") UUID faseId, @Param("categoria") String categoria);

    @Query("""
            select m from Material m
            where m.visivel = true
              and ((:faseId is null and m.faseId is null) or m.faseId = :faseId)
            order by m.publicadoEm desc
            """)
    List<Material> buscarRecomendados(@Param("faseId") UUID faseId);
}

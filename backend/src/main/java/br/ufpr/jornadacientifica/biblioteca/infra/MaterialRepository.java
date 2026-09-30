package br.ufpr.jornadacientifica.biblioteca.infra;

import br.ufpr.jornadacientifica.biblioteca.dominio.Material;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MaterialRepository extends JpaRepository<Material, UUID> {

    @Query("select distinct m.categoria from Material m where m.categoria is not null and m.visivel = true order by m.categoria")
    List<String> listarCategorias();

    List<Material> findAllByProfessorIdOrderByPublicadoEmDesc(UUID professorId);

    // O cast explicito evita que o PostgreSQL infira bytea para parametros nulos.
    @Query(value = """
            select * from bib_material m
            where m.visivel = true
              and (cast(:termo as text) is null
                   or lower(m.titulo) like concat('%', lower(cast(:termo as text)), '%')
                   or lower(m.descricao) like concat('%', lower(cast(:termo as text)), '%'))
              and (cast(:faseId as uuid) is null or m.fase_id = cast(:faseId as uuid))
              and (cast(:categoria as text) is null or m.categoria = cast(:categoria as text))
            order by m.publicado_em desc
            """, nativeQuery = true)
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

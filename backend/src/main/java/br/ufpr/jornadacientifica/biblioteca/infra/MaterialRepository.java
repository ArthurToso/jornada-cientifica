package br.ufpr.jornadacientifica.biblioteca.infra;

import br.ufpr.jornadacientifica.biblioteca.dominio.Material;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface MaterialRepository extends JpaRepository<Material, UUID> {

    List<String> findDistinctCategoriaByCategoriaIsNotNullOrderByCategoriaAsc();
}

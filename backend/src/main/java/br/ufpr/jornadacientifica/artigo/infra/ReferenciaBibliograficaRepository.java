package br.ufpr.jornadacientifica.artigo.infra;

import br.ufpr.jornadacientifica.artigo.dominio.ReferenciaBibliografica;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ReferenciaBibliograficaRepository extends JpaRepository<ReferenciaBibliografica, UUID> {
    List<ReferenciaBibliografica> findByAlunoIdOrderByCriadoEmAsc(UUID alunoId);
}

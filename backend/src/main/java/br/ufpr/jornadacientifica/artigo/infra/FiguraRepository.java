package br.ufpr.jornadacientifica.artigo.infra;

import br.ufpr.jornadacientifica.artigo.dominio.Figura;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface FiguraRepository extends JpaRepository<Figura, UUID> {
    List<Figura> findByAlunoIdAndEtapaIdOrderByOrdemAsc(UUID alunoId, UUID etapaId);
}

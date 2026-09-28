package br.ufpr.jornadacientifica.gamificacao.infra;

import br.ufpr.jornadacientifica.gamificacao.dominio.Beneficio;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface BeneficioRepository extends JpaRepository<Beneficio, UUID> {

    List<Beneficio> findByProfessorIdOrderByCriadoEmAsc(UUID professorId);

    /** Os que valem para as concessoes novas: do professor, da fase, ativos (JC0081). */
    List<Beneficio> findByProfessorIdAndFaseIdAndAtivoTrueOrderByCriadoEmAsc(UUID professorId, UUID faseId);
}

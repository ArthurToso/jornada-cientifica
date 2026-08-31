package br.ufpr.jornadacientifica.submissao.infra;

import br.ufpr.jornadacientifica.submissao.dominio.Feedback;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface FeedbackRepository extends JpaRepository<Feedback, UUID> {

    Optional<Feedback> findBySubmissaoId(UUID submissaoId);

    boolean existsBySubmissaoId(UUID submissaoId);

    /** Carrega os feedbacks de varias submissoes de uma vez (evita N+1 no historico). */
    List<Feedback> findBySubmissaoIdIn(List<UUID> submissaoIds);

    /** Pareceres que um professor ja registrou, do mais recente para o mais antigo. */
    List<Feedback> findByProfessorIdOrderByAvaliadoEmDesc(UUID professorId);
}

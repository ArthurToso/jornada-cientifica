package br.ufpr.jornadacientifica.submissao.infra;

import br.ufpr.jornadacientifica.submissao.dominio.Feedback;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface FeedbackRepository extends JpaRepository<Feedback, UUID> {

    Optional<Feedback> findBySubmissaoId(UUID submissaoId);

    boolean existsBySubmissaoId(UUID submissaoId);
}

package br.ufpr.jornadacientifica.submissao.infra;

import br.ufpr.jornadacientifica.submissao.dominio.ArquivoDaSubmissao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ArquivoDaSubmissaoRepository extends JpaRepository<ArquivoDaSubmissao, UUID> {

    List<ArquivoDaSubmissao> findBySubmissaoIdOrderByOrdem(UUID submissaoId);
}

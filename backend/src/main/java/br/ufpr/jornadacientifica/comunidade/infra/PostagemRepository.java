package br.ufpr.jornadacientifica.comunidade.infra;

import br.ufpr.jornadacientifica.comunidade.dominio.Postagem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface PostagemRepository extends JpaRepository<Postagem, UUID> {

    /** Mais recente primeiro (RF43). A fixacao (RF61) muda esta ordem na JC0061. */
    List<Postagem> findAllByOrderByPublicadaEmDesc();
}

package br.ufpr.jornadacientifica.comunidade.infra;

import br.ufpr.jornadacientifica.comunidade.dominio.Postagem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface PostagemRepository extends JpaRepository<Postagem, UUID> {

    /**
     * A ordem da lista do forum (RF43, RF61), num metodo derivado do Spring Data:
     * 1. fixadas antes das demais (fixada desc: true vem antes de false);
     * 2. entre as fixadas, a fixada por ultimo primeiro (fixadaEm desc);
     * 3. entre as nao fixadas, a publicada por ultimo primeiro (publicadaEm desc).
     * Nas nao fixadas o fixadaEm e sempre nulo (CHECK da V44), entao o passo 2 empata
     * todas elas e quem decide e o passo 3.
     */
    List<Postagem> findAllByOrderByFixadaDescFixadaEmDescPublicadaEmDesc();
}

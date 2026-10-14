package br.ufpr.jornadacientifica.comunidade.infra;

import br.ufpr.jornadacientifica.comunidade.dominio.Comentario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ComentarioRepository extends JpaRepository<Comentario, UUID> {

    /** Comentarios de uma postagem, do mais antigo para o mais recente (decisao de 13/10/2026). */
    List<Comentario> findAllByPostagemIdOrderByPublicadoEmAsc(UUID postagemId);

    /**
     * Apaga todos os comentarios de uma postagem (JC0060). Metodo derivado do Spring
     * Data: ele primeiro carrega os comentarios e depois apaga um por um, por isso
     * precisa rodar dentro de uma transacao, a do PostagemService.excluir.
     */
    void deleteAllByPostagemId(UUID postagemId);
}

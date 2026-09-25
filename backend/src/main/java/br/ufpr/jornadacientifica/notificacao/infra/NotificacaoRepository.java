package br.ufpr.jornadacientifica.notificacao.infra;

import br.ufpr.jornadacientifica.notificacao.dominio.Notificacao;
import br.ufpr.jornadacientifica.notificacao.dominio.TipoNotificacao;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface NotificacaoRepository extends JpaRepository<Notificacao, UUID> {

    /** A ordem vem do nome do metodo; o Pageable so corta a pagina. */
    Page<Notificacao> findByDestinatarioIdOrderByCriadaEmDesc(UUID destinatarioId, Pageable pagina);

    /** Usa o indice (destinatario_id, lida_em) da V20: e a consulta que o sino repete. */
    long countByDestinatarioIdAndLidaEmIsNull(UUID destinatarioId);

    List<Notificacao> findByDestinatarioIdAndLidaEmIsNull(UUID destinatarioId);

    boolean existsByDestinatarioIdAndTipoAndOrigemId(UUID destinatarioId, TipoNotificacao tipo, UUID origemId);
}

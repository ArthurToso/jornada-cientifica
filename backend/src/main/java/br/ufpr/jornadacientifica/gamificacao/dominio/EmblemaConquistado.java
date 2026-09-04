package br.ufpr.jornadacientifica.gamificacao.dominio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Marca que uma jornada desbloqueou um emblema. Uma linha por par
 * (jornada, emblema) — a UNIQUE da migration V11 e o que impede conceder o mesmo
 * emblema duas vezes quando a fase e reaprovada.
 *
 * Nunca e removida: um emblema conquistado nao se perde, nem quando o aluno reabre
 * uma etapa ja aprovada (regra 3 — o XP tambem nao volta atras).
 */
@Entity
@Table(name = "gam_emblema_conquistado")
public class EmblemaConquistado {

    @Id
    private UUID id;

    @Column(name = "jornada_id", nullable = false)
    private UUID jornadaId;

    @Column(name = "emblema_id", nullable = false)
    private UUID emblemaId;

    @Column(name = "conquistado_em", nullable = false)
    private Instant conquistadoEm;

    protected EmblemaConquistado() {
        // exigido pelo JPA
    }

    public EmblemaConquistado(UUID jornadaId, UUID emblemaId) {
        this.id = UUID.randomUUID();
        this.jornadaId = Objects.requireNonNull(jornadaId, "jornadaId e obrigatorio");
        this.emblemaId = Objects.requireNonNull(emblemaId, "emblemaId e obrigatorio");
        this.conquistadoEm = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getJornadaId() {
        return jornadaId;
    }

    public UUID getEmblemaId() {
        return emblemaId;
    }

    public Instant getConquistadoEm() {
        return conquistadoEm;
    }
}

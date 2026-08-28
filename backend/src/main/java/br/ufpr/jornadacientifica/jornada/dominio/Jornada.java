package br.ufpr.jornadacientifica.jornada.dominio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Progresso geral de um aluno na plataforma. Um aluno, uma jornada (aluno_id e
 * UNIQUE na migration). alunoId e opaco: aponta pro Usuario de identidade, sem
 * foreign key entre modulos — resolvido via IdentidadeFacade quando necessario.
 */
@Entity
@Table(name = "jrn_jornada")
public class Jornada {

    @Id
    private UUID id;

    @Column(name = "aluno_id", nullable = false)
    private UUID alunoId;

    @Column(name = "xp_total", nullable = false)
    private int xpTotal;

    @Column(name = "iniciada_em", nullable = false)
    private Instant iniciadaEm;

    protected Jornada() {
        // exigido pelo JPA
    }

    public Jornada(UUID alunoId) {
        this.id = UUID.randomUUID();
        this.alunoId = Objects.requireNonNull(alunoId, "alunoId e obrigatorio");
        this.xpTotal = 0;
        this.iniciadaEm = Instant.now();
    }

    /**
     * Credita XP ao total da jornada. Quem decide QUANDO creditar (ex: so na primeira
     * aprovacao de uma etapa) e o chamador — este metodo so soma, sem verificar
     * duplicidade.
     */
    public void creditarXp(int xp) {
        if (xp < 0) {
            throw new IllegalArgumentException("xp nao pode ser negativo: " + xp);
        }
        this.xpTotal += xp;
    }

    public UUID getId() {
        return id;
    }

    public UUID getAlunoId() {
        return alunoId;
    }

    public int getXpTotal() {
        return xpTotal;
    }

    public Instant getIniciadaEm() {
        return iniciadaEm;
    }
}

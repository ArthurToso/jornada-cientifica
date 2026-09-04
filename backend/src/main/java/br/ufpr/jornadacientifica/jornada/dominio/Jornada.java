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
 *
 * Esta entidade NAO guarda XP. Ate a migration V13 havia uma coluna xp_total aqui; o
 * XP passou a ser do modulo gamificacao (ADR-005), que o acumula reagindo a eventos.
 * Quem precisa do XP do aluno chama GET /api/gamificacao/conquistas — jornada nao
 * conhece gamificacao.
 */
@Entity
@Table(name = "jrn_jornada")
public class Jornada {

    @Id
    private UUID id;

    @Column(name = "aluno_id", nullable = false)
    private UUID alunoId;

    @Column(name = "iniciada_em", nullable = false)
    private Instant iniciadaEm;

    protected Jornada() {
        // exigido pelo JPA
    }

    public Jornada(UUID alunoId) {
        this.id = UUID.randomUUID();
        this.alunoId = Objects.requireNonNull(alunoId, "alunoId e obrigatorio");
        this.iniciadaEm = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getAlunoId() {
        return alunoId;
    }

    public Instant getIniciadaEm() {
        return iniciadaEm;
    }
}

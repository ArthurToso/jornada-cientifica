package br.ufpr.jornadacientifica.submissao.dominio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Avaliacao do professor sobre UMA submissao especifica. Imutavel, como Submissao —
 * so getters, nenhum metodo de mudanca de estado. Se o professor mudar de ideia, o
 * caminho e o aluno reenviar (nova Submissao) e receber um novo Feedback; a avaliacao
 * anterior fica no historico (regra 2).
 *
 * submissaoId tem foreign key de verdade (mesmo modulo). professorId e opaco: aponta
 * pro Usuario de identidade, sem FK entre modulos.
 */
@Entity
@Table(name = "sub_feedback")
public class Feedback {

    @Id
    private UUID id;

    @Column(name = "submissao_id", nullable = false)
    private UUID submissaoId;

    @Column(name = "professor_id", nullable = false)
    private UUID professorId;

    @Enumerated(EnumType.STRING)
    @Column(name = "decisao", nullable = false)
    private Decisao decisao;

    @Column(name = "comentario", nullable = false)
    private String comentario;

    @Column(name = "avaliado_em", nullable = false)
    private Instant avaliadoEm;

    protected Feedback() {
        // exigido pelo JPA
    }

    public Feedback(UUID submissaoId, UUID professorId, Decisao decisao, String comentario) {
        this.id = UUID.randomUUID();
        this.submissaoId = Objects.requireNonNull(submissaoId, "submissaoId e obrigatorio");
        this.professorId = Objects.requireNonNull(professorId, "professorId e obrigatorio");
        this.decisao = Objects.requireNonNull(decisao, "decisao e obrigatoria");
        this.comentario = Objects.requireNonNull(comentario, "comentario e obrigatorio");
        this.avaliadoEm = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getSubmissaoId() {
        return submissaoId;
    }

    public UUID getProfessorId() {
        return professorId;
    }

    public Decisao getDecisao() {
        return decisao;
    }

    public String getComentario() {
        return comentario;
    }

    public Instant getAvaliadoEm() {
        return avaliadoEm;
    }
}

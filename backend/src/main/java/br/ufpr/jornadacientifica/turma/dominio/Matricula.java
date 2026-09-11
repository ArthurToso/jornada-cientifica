package br.ufpr.jornadacientifica.turma.dominio;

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
 * Vinculo entre um aluno e uma turma. alunoId e opaco (idt_usuario, sem FK entre
 * modulos); turmaId aponta para trm_turma, do mesmo modulo, e tem FK de verdade.
 *
 * A linha NUNCA e apagada. Desmatricular leva o estado para INATIVA e a matricula
 * vira historico: o que o aluno ja produziu e os pareceres que ja recebeu continuam
 * fazendo sentido depois.
 *
 * ARMADILHA: o banco garante, por um indice unico parcial (migration V14), que um
 * aluno tem no maximo uma matricula ATIVA. Reativar uma matricula sem antes conferir
 * se ele esta ativo em outra turma explode na hora do flush, e nao na linha da
 * chamada — por isso MatriculaService pergunta antes.
 */
@Entity
@Table(name = "trm_matricula")
public class Matricula {

    @Id
    private UUID id;

    @Column(name = "turma_id", nullable = false)
    private UUID turmaId;

    @Column(name = "aluno_id", nullable = false)
    private UUID alunoId;

    /** STRING e nao ORDINAL: o banco guarda o nome, e o CHECK da V14 espera o nome. */
    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false)
    private EstadoMatricula estado;

    @Column(name = "matriculado_em", nullable = false)
    private Instant matriculadoEm;

    @Column(name = "atualizada_em", nullable = false)
    private Instant atualizadaEm;

    protected Matricula() {
        // exigido pelo JPA
    }

    public Matricula(UUID turmaId, UUID alunoId) {
        this.id = UUID.randomUUID();
        this.turmaId = Objects.requireNonNull(turmaId, "turmaId e obrigatorio");
        this.alunoId = Objects.requireNonNull(alunoId, "alunoId e obrigatorio");
        this.estado = EstadoMatricula.ATIVA;
        Instant agora = Instant.now();
        this.matriculadoEm = agora;
        this.atualizadaEm = agora;
    }

    public void desativar() {
        this.estado = EstadoMatricula.INATIVA;
        this.atualizadaEm = Instant.now();
    }

    /**
     * matriculadoEm nao muda: continua marcando a primeira vez que o aluno entrou
     * nesta turma. Quem quiser a data da reativacao olha atualizadaEm.
     */
    public void reativar() {
        this.estado = EstadoMatricula.ATIVA;
        this.atualizadaEm = Instant.now();
    }

    public boolean estaAtiva() {
        return estado == EstadoMatricula.ATIVA;
    }

    public UUID getId() {
        return id;
    }

    public UUID getTurmaId() {
        return turmaId;
    }

    public UUID getAlunoId() {
        return alunoId;
    }

    public EstadoMatricula getEstado() {
        return estado;
    }

    public Instant getMatriculadoEm() {
        return matriculadoEm;
    }

    public Instant getAtualizadaEm() {
        return atualizadaEm;
    }
}

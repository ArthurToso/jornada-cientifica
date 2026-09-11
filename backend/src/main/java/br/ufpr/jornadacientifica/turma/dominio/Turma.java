package br.ufpr.jornadacientifica.turma.dominio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Turma de um professor. professorId e opaco: aponta pro Usuario de identidade, sem
 * foreign key entre modulos — resolvido via IdentidadeFacade quando o nome do
 * professor for necessario.
 *
 * Os alunos NAO moram aqui: cada vinculo e uma linha de {@link Matricula}, porque o
 * vinculo tem estado proprio (ATIVA/INATIVA) e data.
 */
@Entity
@Table(name = "trm_turma")
public class Turma {

    @Id
    private UUID id;

    @Column(name = "nome", nullable = false)
    private String nome;

    @Column(name = "codigo", nullable = false)
    private String codigo;

    @Column(name = "periodo", nullable = false)
    private String periodo;

    @Column(name = "professor_id", nullable = false)
    private UUID professorId;

    @Column(name = "criada_em", nullable = false)
    private Instant criadaEm;

    protected Turma() {
        // exigido pelo JPA
    }

    public Turma(String nome, String codigo, String periodo, UUID professorId) {
        this.id = UUID.randomUUID();
        this.nome = Objects.requireNonNull(nome, "nome e obrigatorio");
        this.codigo = Objects.requireNonNull(codigo, "codigo e obrigatorio");
        this.periodo = Objects.requireNonNull(periodo, "periodo e obrigatorio");
        this.professorId = Objects.requireNonNull(professorId, "professorId e obrigatorio");
        this.criadaEm = Instant.now();
    }

    /**
     * Regra 6: so o dono da turma mexe nela. A pergunta mora na entidade, e nao no
     * service, para que qualquer caminho que carregue uma Turma tenha a mesma
     * resposta disponivel.
     */
    public boolean pertenceAo(UUID professorId) {
        return this.professorId.equals(professorId);
    }

    public UUID getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getPeriodo() {
        return periodo;
    }

    public UUID getProfessorId() {
        return professorId;
    }

    public Instant getCriadaEm() {
        return criadaEm;
    }
}

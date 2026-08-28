package br.ufpr.jornadacientifica.jornada.dominio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Uma das 5 fases macro da jornada (RNF14: configuravel em banco, nunca hardcoded).
 * Esta semana so a Fase 1 e semeada e exercitada, mas o schema ja comporta as demais.
 */
@Entity
@Table(name = "jrn_fase")
public class Fase {

    @Id
    private UUID id;

    @Column(name = "ordem", nullable = false)
    private int ordem;

    @Column(name = "nome", nullable = false)
    private String nome;

    @Column(name = "descricao", nullable = false)
    private String descricao;

    @Column(name = "tempo_estimado_minutos", nullable = false)
    private int tempoEstimadoMinutos;

    @Column(name = "xp_conclusao", nullable = false)
    private int xpConclusao;

    @Column(name = "criado_em", nullable = false)
    private Instant criadoEm;

    protected Fase() {
        // exigido pelo JPA
    }

    public Fase(int ordem, String nome, String descricao, int tempoEstimadoMinutos, int xpConclusao) {
        this.id = UUID.randomUUID();
        this.ordem = ordem;
        this.nome = Objects.requireNonNull(nome, "nome e obrigatorio");
        this.descricao = Objects.requireNonNull(descricao, "descricao e obrigatoria");
        this.tempoEstimadoMinutos = tempoEstimadoMinutos;
        this.xpConclusao = xpConclusao;
        this.criadoEm = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public int getOrdem() {
        return ordem;
    }

    public String getNome() {
        return nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public int getTempoEstimadoMinutos() {
        return tempoEstimadoMinutos;
    }

    public int getXpConclusao() {
        return xpConclusao;
    }

    public Instant getCriadoEm() {
        return criadoEm;
    }
}

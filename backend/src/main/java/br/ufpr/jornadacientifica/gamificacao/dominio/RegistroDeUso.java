package br.ufpr.jornadacientifica.gamificacao.dominio;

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
 * Uma acao sobre o uso de um beneficio concedido: marcou ou desfez (RF78).
 *
 * So se cria e se le — nao ha metodo que mude um registro. E o historico que a issue
 * pede ("o desfazer tambem fica registrado, nao e apagado"). O estado atual continua em
 * BeneficioConcedido; aqui fica como se chegou nele.
 */
@Entity
@Table(name = "gam_uso_de_beneficio")
public class RegistroDeUso {

    @Id
    private UUID id;

    @Column(name = "concessao_id", nullable = false)
    private UUID concessaoId;

    /** STRING e nao ORDINAL: o banco guarda o nome, e o CHECK da V28 espera o nome. */
    @Enumerated(EnumType.STRING)
    @Column(name = "acao", nullable = false)
    private AcaoDeUso acao;

    @Column(name = "professor_id", nullable = false)
    private UUID professorId;

    @Column(name = "registrado_em", nullable = false)
    private Instant registradoEm;

    protected RegistroDeUso() {
        // exigido pelo JPA
    }

    public RegistroDeUso(UUID concessaoId, AcaoDeUso acao, UUID professorId) {
        this.id = UUID.randomUUID();
        this.concessaoId = Objects.requireNonNull(concessaoId, "concessaoId e obrigatorio");
        this.acao = Objects.requireNonNull(acao, "acao e obrigatoria");
        this.professorId = Objects.requireNonNull(professorId, "professorId e obrigatorio");
        this.registradoEm = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getConcessaoId() {
        return concessaoId;
    }

    public AcaoDeUso getAcao() {
        return acao;
    }

    public UUID getProfessorId() {
        return professorId;
    }

    public Instant getRegistradoEm() {
        return registradoEm;
    }
}

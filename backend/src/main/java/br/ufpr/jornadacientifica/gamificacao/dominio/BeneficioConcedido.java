package br.ufpr.jornadacientifica.gamificacao.dominio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Um beneficio que um aluno ganhou ao concluir uma fase (RF77, ADR-009).
 *
 * A linha NUNCA e apagada: reabrir a fase nao tira o beneficio (mesmo raciocinio do
 * XP, regra 3), e o aluno precisa continuar vendo o que ganhou. Por isso tambem o
 * beneficio concedido nao pode mais ser editado nem apagado pelo professor.
 *
 * utilizadoEm e marcadoPor ficam nulos ate a JC0082, quando o professor marca o uso.
 */
@Entity
@Table(name = "gam_beneficio_concedido")
public class BeneficioConcedido {

    @Id
    private UUID id;

    @Column(name = "beneficio_id", nullable = false)
    private UUID beneficioId;

    @Column(name = "aluno_id", nullable = false)
    private UUID alunoId;

    @Column(name = "concedido_em", nullable = false)
    private Instant concedidoEm;

    @Column(name = "utilizado_em")
    private Instant utilizadoEm;

    @Column(name = "marcado_por")
    private UUID marcadoPor;

    protected BeneficioConcedido() {
        // exigido pelo JPA
    }

    public BeneficioConcedido(UUID beneficioId, UUID alunoId) {
        this.id = UUID.randomUUID();
        this.beneficioId = Objects.requireNonNull(beneficioId, "beneficioId e obrigatorio");
        this.alunoId = Objects.requireNonNull(alunoId, "alunoId e obrigatorio");
        this.concedidoEm = Instant.now();
        this.utilizadoEm = null;
        this.marcadoPor = null;
    }

    public UUID getId() {
        return id;
    }

    public UUID getBeneficioId() {
        return beneficioId;
    }

    public UUID getAlunoId() {
        return alunoId;
    }

    public Instant getConcedidoEm() {
        return concedidoEm;
    }

    public Instant getUtilizadoEm() {
        return utilizadoEm;
    }

    public UUID getMarcadoPor() {
        return marcadoPor;
    }
}

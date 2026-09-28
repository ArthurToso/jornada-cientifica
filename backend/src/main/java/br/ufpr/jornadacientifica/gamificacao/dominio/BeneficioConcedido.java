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
 * utilizadoEm e marcadoPor dizem o estado ATUAL do uso (RF78): nulos enquanto o
 * beneficio esta disponivel. Cada marcacao e cada desfazer tambem viram um
 * RegistroDeUso, que nunca e apagado — e o historico que a JC0082 pede.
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

    public boolean estaUtilizado() {
        return utilizadoEm != null;
    }

    /**
     * Marca que o aluno ja usou o beneficio. Quem chama confere antes se ja estava
     * marcado (e responde 409); aqui a guarda so impede um estado incoerente.
     */
    public void marcarComoUtilizado(UUID professorId) {
        if (estaUtilizado()) {
            throw new IllegalStateException("O beneficio ja esta marcado como utilizado.");
        }
        this.utilizadoEm = Instant.now();
        this.marcadoPor = Objects.requireNonNull(professorId, "professorId e obrigatorio");
    }

    /** Desfaz uma marcacao errada: o beneficio volta a ficar disponivel. */
    public void desfazerUso() {
        if (!estaUtilizado()) {
            throw new IllegalStateException("O beneficio nao esta marcado como utilizado.");
        }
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

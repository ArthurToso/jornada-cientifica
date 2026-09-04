package br.ufpr.jornadacientifica.gamificacao.dominio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Avisa o aluno de que ele subiu de nivel (RF36). Uma linha por nivel alcancado.
 *
 * A tabela nao tem coluna "tipo": hoje a unica notificacao da plataforma e a de
 * subida de nivel, e uma coluna de tipo com um valor so seria abstracao sem segundo
 * caso concreto. Quando aparecer a segunda, ela entra numa migration nova.
 */
@Entity
@Table(name = "gam_notificacao_nivel")
public class NotificacaoDeNivel {

    @Id
    private UUID id;

    @Column(name = "jornada_id", nullable = false)
    private UUID jornadaId;

    @Column(name = "nivel_numero", nullable = false)
    private int nivelNumero;

    @Column(name = "nivel_nome", nullable = false)
    private String nivelNome;

    @Column(name = "lida", nullable = false)
    private boolean lida;

    @Column(name = "criada_em", nullable = false)
    private Instant criadaEm;

    protected NotificacaoDeNivel() {
        // exigido pelo JPA
    }

    public NotificacaoDeNivel(UUID jornadaId, int nivelNumero, String nivelNome) {
        this.id = UUID.randomUUID();
        this.jornadaId = Objects.requireNonNull(jornadaId, "jornadaId e obrigatorio");
        this.nivelNumero = nivelNumero;
        this.nivelNome = Objects.requireNonNull(nivelNome, "nivelNome e obrigatorio");
        this.lida = false;
        this.criadaEm = Instant.now();
    }

    public void marcarComoLida() {
        this.lida = true;
    }

    public UUID getId() {
        return id;
    }

    public UUID getJornadaId() {
        return jornadaId;
    }

    public int getNivelNumero() {
        return nivelNumero;
    }

    public String getNivelNome() {
        return nivelNome;
    }

    public boolean isLida() {
        return lida;
    }

    public Instant getCriadaEm() {
        return criadaEm;
    }
}

package br.ufpr.jornadacientifica.gamificacao.dominio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Um degrau da escada de niveis. O limiar e configuravel em banco (RF08): mudar o
 * xpMinimo de uma linha muda o nivel de todo mundo na proxima leitura, sem deploy.
 */
@Entity
@Table(name = "gam_nivel")
public class Nivel {

    @Id
    private UUID id;

    @Column(name = "numero", nullable = false)
    private int numero;

    @Column(name = "nome", nullable = false)
    private String nome;

    @Column(name = "xp_minimo", nullable = false)
    private int xpMinimo;

    @Column(name = "criado_em", nullable = false)
    private Instant criadoEm;

    protected Nivel() {
        // exigido pelo JPA
    }

    public Nivel(int numero, String nome, int xpMinimo) {
        if (xpMinimo < 0) {
            throw new IllegalArgumentException("xpMinimo nao pode ser negativo: " + xpMinimo);
        }
        this.id = UUID.randomUUID();
        this.numero = numero;
        this.nome = Objects.requireNonNull(nome, "nome e obrigatorio");
        this.xpMinimo = xpMinimo;
        this.criadoEm = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public int getNumero() {
        return numero;
    }

    public String getNome() {
        return nome;
    }

    public int getXpMinimo() {
        return xpMinimo;
    }

    public Instant getCriadoEm() {
        return criadoEm;
    }
}

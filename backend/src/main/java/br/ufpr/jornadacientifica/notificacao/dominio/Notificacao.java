package br.ufpr.jornadacientifica.notificacao.dominio;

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
 * Um aviso para um usuario, no sino (RF79).
 *
 * Titulo, texto e link ja chegam prontos na criacao e nunca mudam: a notificacao e o
 * registro do que aconteceu naquele momento, como um feedback. O unico estado que muda e
 * a leitura, por marcarComoLida().
 */
@Entity
@Table(name = "ntf_notificacao")
public class Notificacao {

    @Id
    private UUID id;

    @Column(name = "destinatario_id", nullable = false)
    private UUID destinatarioId;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo", nullable = false)
    private TipoNotificacao tipo;

    @Column(name = "titulo", nullable = false)
    private String titulo;

    @Column(name = "texto", nullable = false)
    private String texto;

    @Column(name = "link", nullable = false)
    private String link;

    @Column(name = "origem_id", nullable = false)
    private UUID origemId;

    @Column(name = "lida_em")
    private Instant lidaEm;

    @Column(name = "criada_em", nullable = false)
    private Instant criadaEm;

    protected Notificacao() {
        // exigido pelo JPA
    }

    public Notificacao(
            UUID destinatarioId, TipoNotificacao tipo, String titulo, String texto, String link, UUID origemId) {
        this.id = UUID.randomUUID();
        this.destinatarioId = Objects.requireNonNull(destinatarioId, "destinatarioId e obrigatorio");
        this.tipo = Objects.requireNonNull(tipo, "tipo e obrigatorio");
        this.titulo = Objects.requireNonNull(titulo, "titulo e obrigatorio");
        this.texto = Objects.requireNonNull(texto, "texto e obrigatorio");
        this.link = Objects.requireNonNull(link, "link e obrigatorio");
        this.origemId = Objects.requireNonNull(origemId, "origemId e obrigatorio");
        this.lidaEm = null;
        this.criadaEm = Instant.now();
    }

    /**
     * Marca como vista. Ler de novo nao troca a data: o que fica registrado e a primeira
     * vez que o usuario abriu o aviso.
     */
    public void marcarComoLida() {
        if (this.lidaEm != null) {
            return;
        }
        this.lidaEm = Instant.now();
    }

    public boolean isLida() {
        return lidaEm != null;
    }

    public boolean pertenceA(UUID usuarioId) {
        return destinatarioId.equals(usuarioId);
    }

    public UUID getId() {
        return id;
    }

    public UUID getDestinatarioId() {
        return destinatarioId;
    }

    public TipoNotificacao getTipo() {
        return tipo;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getTexto() {
        return texto;
    }

    public String getLink() {
        return link;
    }

    public UUID getOrigemId() {
        return origemId;
    }

    public Instant getLidaEm() {
        return lidaEm;
    }

    public Instant getCriadaEm() {
        return criadaEm;
    }
}

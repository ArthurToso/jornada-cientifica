package br.ufpr.jornadacientifica.comunidade.dominio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Comentario de texto simples numa postagem do forum (RF45).
 *
 * <p>Guarda o {@code postagemId}, e nao uma referencia {@code @ManyToOne} para
 * {@link Postagem}: o comentario so precisa saber de qual postagem e, e a lista de
 * comentarios e sempre buscada por postagem no repository. Um relacionamento JPA traria
 * carregamento preguicoso (lazy loading) e a pergunta de quando a postagem e lida, sem
 * nenhum ganho aqui. A integridade fica com a FK da V43.
 */
@Entity
@Table(name = "com_comentario")
public class Comentario {

    /** RF64. Mesmo limite da coluna com_comentario.conteudo e do contador da tela. */
    public static final int TAMANHO_MAXIMO = 500;

    @Id
    private UUID id;

    @Column(name = "postagem_id", nullable = false)
    private UUID postagemId;

    @Column(name = "autor_id", nullable = false)
    private UUID autorId;

    @Column(name = "conteudo", nullable = false, length = TAMANHO_MAXIMO)
    private String conteudo;

    @Column(name = "publicado_em", nullable = false)
    private Instant publicadoEm;

    protected Comentario() {
        // exigido pelo JPA
    }

    private Comentario(UUID postagemId, UUID autorId, String conteudo, Instant publicadoEm) {
        this.id = UUID.randomUUID();
        this.postagemId = postagemId;
        this.autorId = autorId;
        this.conteudo = conteudo;
        this.publicadoEm = publicadoEm;
    }

    /**
     * Cria o comentario. O texto e guardado sem os espacos das pontas, e o limite de 500
     * caracteres e conferido ja sem eles (RF64): e a mesma conta que o contador da tela
     * faz, entao o botao liberado na tela nunca e recusado aqui por causa de espaco.
     *
     * @throws IllegalArgumentException se o texto estiver vazio ou passar de 500 caracteres
     */
    public static Comentario comentar(UUID postagemId, UUID autorId, String texto, Instant agora) {
        Objects.requireNonNull(postagemId, "postagemId e obrigatorio");
        Objects.requireNonNull(autorId, "autorId e obrigatorio");
        Objects.requireNonNull(agora, "agora e obrigatorio");
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException("comentario e obrigatorio");
        }
        String semEspacosNasPontas = texto.trim();
        if (semEspacosNasPontas.length() > TAMANHO_MAXIMO) {
            throw new IllegalArgumentException("comentario passa de " + TAMANHO_MAXIMO + " caracteres");
        }
        return new Comentario(postagemId, autorId, semEspacosNasPontas, agora);
    }

    /**
     * Quem pode excluir este comentario: o autor (RF46) ou qualquer professor (RF47). Mesma
     * regra de {@link Postagem#podeSerExcluidaPor}.
     */
    public boolean podeSerExcluidoPor(UUID usuarioId, boolean ehProfessor) {
        if (ehProfessor) {
            return true;
        }
        return autorId.equals(usuarioId);
    }

    public UUID getId() { return id; }
    public UUID getPostagemId() { return postagemId; }
    public UUID getAutorId() { return autorId; }
    public String getConteudo() { return conteudo; }
    public Instant getPublicadoEm() { return publicadoEm; }
}

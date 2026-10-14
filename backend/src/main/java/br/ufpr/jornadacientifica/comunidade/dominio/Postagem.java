package br.ufpr.jornadacientifica.comunidade.dominio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Postagem do forum da Comunidade (RF42). O forum e unico: toda postagem e vista por
 * qualquer usuario autenticado, sem recorte por turma (decisao de 08/10/2026).
 *
 * <p>O conteudo chega aqui ja conferido por {@link ConteudoDaPostagem}: ler o Delta
 * precisa do ObjectMapper do Spring, e a entidade nao recebe bean.
 */
@Entity
@Table(name = "com_postagem")
public class Postagem {

    public static final int TAMANHO_MAXIMO_DO_TITULO = 200;

    @Id
    private UUID id;

    @Column(name = "autor_id", nullable = false)
    private UUID autorId;

    @Column(name = "fase_id", nullable = false)
    private UUID faseId;

    @Column(name = "titulo", nullable = false, length = TAMANHO_MAXIMO_DO_TITULO)
    private String titulo;

    @Column(name = "conteudo", nullable = false)
    private String conteudo;

    @Column(name = "publicada_em", nullable = false)
    private Instant publicadaEm;

    /** RF61. So o professor muda, pelo PUT de fixacao (o @PreAuthorize barra o aluno). */
    @Column(name = "fixada", nullable = false)
    private boolean fixada;

    /** Quando foi fixada; nulo se nao estiver. Ordena as fixadas entre si. */
    @Column(name = "fixada_em")
    private Instant fixadaEm;

    protected Postagem() {
        // exigido pelo JPA
    }

    private Postagem(UUID autorId, UUID faseId, String titulo, String conteudo, Instant publicadaEm) {
        this.id = UUID.randomUUID();
        this.autorId = autorId;
        this.faseId = faseId;
        this.titulo = titulo;
        this.conteudo = conteudo;
        this.publicadaEm = publicadaEm;
        this.fixada = false;
        this.fixadaEm = null;
    }

    /**
     * Cria a postagem.
     *
     * @throws IllegalArgumentException se o titulo estiver em branco ou passar do limite,
     *                                  ou se o conteudo estiver em branco
     */
    public static Postagem publicar(UUID autorId, UUID faseId, String titulo, String conteudo, Instant agora) {
        Objects.requireNonNull(autorId, "autorId e obrigatorio");
        Objects.requireNonNull(agora, "agora e obrigatorio");
        if (faseId == null) {
            throw new IllegalArgumentException("fase e obrigatoria");
        }
        validarTitulo(titulo);
        if (conteudo == null || conteudo.isBlank()) {
            throw new IllegalArgumentException("conteudo e obrigatorio");
        }
        return new Postagem(autorId, faseId, titulo.trim(), conteudo, agora);
    }

    /**
     * Quem pode excluir esta postagem: o autor (RF46) ou qualquer professor (RF47). Sem
     * recorte por turma, porque o forum e um so (decisao de 08/10/2026).
     *
     * A regra mora so aqui. O service usa este metodo para barrar o DELETE e tambem para
     * preencher o {@code podeExcluir} que a tela usa para mostrar ou esconder o botao.
     */
    public boolean podeSerExcluidaPor(UUID usuarioId, boolean ehProfessor) {
        if (ehProfessor) {
            return true;
        }
        return autorId.equals(usuarioId);
    }

    /**
     * Fixa a postagem no topo do forum. RF61.
     *
     * Fixar de novo uma postagem ja fixada nao muda nada: ela mantem a data da primeira
     * fixacao e nao "pula" para cima das outras so por um segundo clique.
     */
    public void fixar(Instant agora) {
        Objects.requireNonNull(agora, "agora e obrigatorio");
        if (fixada) {
            return;
        }
        this.fixada = true;
        this.fixadaEm = agora;
    }

    /** Tira a postagem do topo; ela volta ao seu lugar pela data de publicacao. RF61. */
    public void desafixar() {
        this.fixada = false;
        this.fixadaEm = null;
    }

    private static void validarTitulo(String titulo) {
        if (titulo == null || titulo.isBlank()) {
            throw new IllegalArgumentException("titulo e obrigatorio");
        }
        if (titulo.trim().length() > TAMANHO_MAXIMO_DO_TITULO) {
            throw new IllegalArgumentException("titulo passa de " + TAMANHO_MAXIMO_DO_TITULO + " caracteres");
        }
    }

    public UUID getId() { return id; }
    public UUID getAutorId() { return autorId; }
    public UUID getFaseId() { return faseId; }
    public String getTitulo() { return titulo; }
    public String getConteudo() { return conteudo; }
    public Instant getPublicadaEm() { return publicadaEm; }
    public boolean isFixada() { return fixada; }
    public Instant getFixadaEm() { return fixadaEm; }
}

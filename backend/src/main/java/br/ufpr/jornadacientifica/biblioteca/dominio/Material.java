package br.ufpr.jornadacientifica.biblioteca.dominio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "bib_material")
public class Material {

    public static final int TAMANHO_MAXIMO_DO_TITULO = 150;
    public static final int TAMANHO_MAXIMO_DA_DESCRICAO = 2000;
    public static final int TAMANHO_MAXIMO_DA_CATEGORIA = 100;

    @Id
    private UUID id;

    @Column(name = "arquivo_id", nullable = false)
    private UUID arquivoId;

    @Column(name = "professor_id", nullable = false)
    private UUID professorId;

    @Column(name = "fase_id")
    private UUID faseId;

    @Column(name = "titulo", nullable = false, length = TAMANHO_MAXIMO_DO_TITULO)
    private String titulo;

    @Column(name = "descricao", nullable = false, length = TAMANHO_MAXIMO_DA_DESCRICAO)
    private String descricao;

    @Column(name = "categoria", length = TAMANHO_MAXIMO_DA_CATEGORIA)
    private String categoria;

    @Column(name = "visivel", nullable = false)
    private boolean visivel;

    @Column(name = "publicado_em", nullable = false)
    private Instant publicadoEm;

    @Column(name = "visualizacoes", nullable = false)
    private long visualizacoes;

    @Column(name = "downloads", nullable = false)
    private long downloads;

    protected Material() {
        // exigido pelo JPA
    }

    public Material(
            UUID arquivoId,
            UUID professorId,
            UUID faseId,
            String titulo,
            String descricao,
            String categoria) {
        this.id = UUID.randomUUID();
        this.arquivoId = Objects.requireNonNull(arquivoId, "arquivoId e obrigatorio");
        this.professorId = Objects.requireNonNull(professorId, "professorId e obrigatorio");
        this.faseId = faseId;
        validarMetadados(titulo, descricao, categoria);
        this.titulo = titulo.trim();
        this.descricao = descricao.trim();
        this.categoria = categoria == null || categoria.isBlank() ? null : categoria.trim();
        this.visivel = true;
        this.publicadoEm = Instant.now();
        this.visualizacoes = 0;
        this.downloads = 0;
    }

    public static void validarMetadados(String titulo, String descricao, String categoria) {
        exigirTexto(titulo, "titulo", TAMANHO_MAXIMO_DO_TITULO);
        exigirTexto(descricao, "descricao", TAMANHO_MAXIMO_DA_DESCRICAO);
        if (categoria != null && !categoria.isBlank() && categoria.trim().length() > TAMANHO_MAXIMO_DA_CATEGORIA) {
            throw new IllegalArgumentException("categoria passa de " + TAMANHO_MAXIMO_DA_CATEGORIA + " caracteres");
        }
    }

    public boolean pertenceAo(UUID professorId) {
        return this.professorId.equals(professorId);
    }

    public void atualizarMetadados(
            UUID faseId, String titulo, String descricao, String categoria) {
        validarMetadados(titulo, descricao, categoria);
        this.faseId = faseId;
        this.titulo = titulo.trim();
        this.descricao = descricao.trim();
        this.categoria = categoria == null || categoria.isBlank() ? null : categoria.trim();
    }

    public void alterarVisibilidade(boolean visivel) {
        this.visivel = visivel;
    }

    public void substituirArquivo(UUID arquivoId) {
        this.arquivoId = Objects.requireNonNull(arquivoId, "arquivoId e obrigatorio");
    }

    private static void exigirTexto(String valor, String campo, int tamanhoMaximo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(campo + " e obrigatorio");
        }
        if (valor.trim().length() > tamanhoMaximo) {
            throw new IllegalArgumentException(campo + " passa de " + tamanhoMaximo + " caracteres");
        }
    }

    public UUID getId() { return id; }
    public UUID getArquivoId() { return arquivoId; }
    public UUID getProfessorId() { return professorId; }
    public UUID getFaseId() { return faseId; }
    public String getTitulo() { return titulo; }
    public String getDescricao() { return descricao; }
    public String getCategoria() { return categoria; }
    public boolean isVisivel() { return visivel; }
    public Instant getPublicadoEm() { return publicadoEm; }
    public long getVisualizacoes() { return visualizacoes; }
    public long getDownloads() { return downloads; }

    public void registrarVisualizacao() { visualizacoes++; }
    public void registrarDownload() { downloads++; }
}

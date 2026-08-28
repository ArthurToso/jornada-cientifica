package br.ufpr.jornadacientifica.arquivo.dominio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Metadado de um arquivo enviado. O conteudo em si NAO fica no banco: e gravado no
 * filesystem local e a linha guarda so o caminho (decisao provisoria desta semana —
 * nao sobrevive a um deploy com filesystem efemero, mas atende a demonstracao).
 *
 * enviadoPor e opaco: aponta pro Usuario de identidade, sem FK entre modulos.
 */
@Entity
@Table(name = "arq_arquivo")
public class Arquivo {

    @Id
    private UUID id;

    @Column(name = "nome_original", nullable = false)
    private String nomeOriginal;

    @Column(name = "caminho_armazenamento", nullable = false)
    private String caminhoArmazenamento;

    @Column(name = "tipo_conteudo", nullable = false)
    private String tipoConteudo;

    @Column(name = "tamanho_bytes", nullable = false)
    private long tamanhoBytes;

    @Column(name = "enviado_por", nullable = false)
    private UUID enviadoPor;

    @Column(name = "enviado_em", nullable = false)
    private Instant enviadoEm;

    protected Arquivo() {
        // exigido pelo JPA
    }

    /**
     * Diferente das outras entidades do projeto, o id vem de fora em vez de ser gerado
     * aqui: o nome do arquivo no disco E o id, entao quem grava precisa conhece-lo
     * antes de montar o caminho. Continua sendo um UUID gerado na aplicacao.
     */
    public Arquivo(
            UUID id,
            String nomeOriginal,
            String caminhoArmazenamento,
            String tipoConteudo,
            long tamanhoBytes,
            UUID enviadoPor) {
        this.id = Objects.requireNonNull(id, "id e obrigatorio");
        this.nomeOriginal = Objects.requireNonNull(nomeOriginal, "nomeOriginal e obrigatorio");
        this.caminhoArmazenamento = Objects.requireNonNull(caminhoArmazenamento, "caminhoArmazenamento e obrigatorio");
        this.tipoConteudo = Objects.requireNonNull(tipoConteudo, "tipoConteudo e obrigatorio");
        this.tamanhoBytes = tamanhoBytes;
        this.enviadoPor = Objects.requireNonNull(enviadoPor, "enviadoPor e obrigatorio");
        this.enviadoEm = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public String getNomeOriginal() {
        return nomeOriginal;
    }

    public String getCaminhoArmazenamento() {
        return caminhoArmazenamento;
    }

    public String getTipoConteudo() {
        return tipoConteudo;
    }

    public long getTamanhoBytes() {
        return tamanhoBytes;
    }

    public UUID getEnviadoPor() {
        return enviadoPor;
    }

    public Instant getEnviadoEm() {
        return enviadoEm;
    }
}

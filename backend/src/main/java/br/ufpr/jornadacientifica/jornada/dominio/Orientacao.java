package br.ufpr.jornadacientifica.jornada.dominio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Texto + anexo opcional que o professor publica no inicio de uma fase. Diferente de
 * Submissao/Feedback, Orientacao NAO segue a regra de imutabilidade — o professor pode
 * revisar o texto, e a versao anterior nao precisa ficar registrada. anexoArquivoId e
 * uma referencia opaca pro futuro modulo `arquivo` (sem FK, sem armazenamento de fato
 * ainda).
 */
@Entity
@Table(name = "jrn_orientacao")
public class Orientacao {

    @Id
    private UUID id;

    @Column(name = "fase_id", nullable = false)
    private UUID faseId;

    @Column(name = "texto", nullable = false)
    private String texto;

    @Column(name = "anexo_arquivo_id")
    private UUID anexoArquivoId;

    @Column(name = "publicada_em", nullable = false)
    private Instant publicadaEm;

    @Column(name = "atualizada_em", nullable = false)
    private Instant atualizadaEm;

    protected Orientacao() {
        // exigido pelo JPA
    }

    public Orientacao(UUID faseId, String texto) {
        this.id = UUID.randomUUID();
        this.faseId = Objects.requireNonNull(faseId, "faseId e obrigatorio");
        this.texto = Objects.requireNonNull(texto, "texto e obrigatorio");
        this.anexoArquivoId = null;
        Instant agora = Instant.now();
        this.publicadaEm = agora;
        this.atualizadaEm = agora;
    }

    /**
     * Revisa o texto da orientacao. publicadaEm nao muda (marca a primeira
     * publicacao); atualizadaEm passa a refletir esta edicao.
     */
    public void atualizarTexto(String novoTexto) {
        this.texto = Objects.requireNonNull(novoTexto, "texto e obrigatorio");
        this.atualizadaEm = Instant.now();
    }

    public void anexar(UUID arquivoId) {
        this.anexoArquivoId = Objects.requireNonNull(arquivoId, "arquivoId e obrigatorio");
        this.atualizadaEm = Instant.now();
    }

    public void removerAnexo() {
        this.anexoArquivoId = null;
        this.atualizadaEm = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getFaseId() {
        return faseId;
    }

    public String getTexto() {
        return texto;
    }

    public UUID getAnexoArquivoId() {
        return anexoArquivoId;
    }

    public Instant getPublicadaEm() {
        return publicadaEm;
    }

    public Instant getAtualizadaEm() {
        return atualizadaEm;
    }
}

package br.ufpr.jornadacientifica.jornada.dominio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Um arquivo anexado a uma orientacao. Uma orientacao tem zero ou mais.
 *
 * arquivoId e uma referencia opaca ao modulo {@code arquivo}: guardamos so o UUID,
 * sem foreign key, e o metadado (nome, tipo, tamanho) e resolvido pela ArquivoFacade
 * na hora de montar a resposta.
 *
 * ordem existe para o professor controlar em que sequencia os anexos aparecem para o
 * aluno — sem ela a listagem dependeria da ordem que o banco resolvesse devolver.
 */
@Entity
@Table(name = "jrn_orientacao_anexo")
public class AnexoDaOrientacao {

    @Id
    private UUID id;

    @Column(name = "orientacao_id", nullable = false)
    private UUID orientacaoId;

    @Column(name = "arquivo_id", nullable = false)
    private UUID arquivoId;

    @Column(name = "ordem", nullable = false)
    private int ordem;

    @Column(name = "anexado_em", nullable = false)
    private Instant anexadoEm;

    protected AnexoDaOrientacao() {
        // exigido pelo JPA
    }

    public AnexoDaOrientacao(UUID orientacaoId, UUID arquivoId, int ordem) {
        this.id = UUID.randomUUID();
        this.orientacaoId = Objects.requireNonNull(orientacaoId, "orientacaoId e obrigatorio");
        this.arquivoId = Objects.requireNonNull(arquivoId, "arquivoId e obrigatorio");
        this.ordem = ordem;
        this.anexadoEm = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getOrientacaoId() {
        return orientacaoId;
    }

    public UUID getArquivoId() {
        return arquivoId;
    }

    public int getOrdem() {
        return ordem;
    }

    public Instant getAnexadoEm() {
        return anexadoEm;
    }
}

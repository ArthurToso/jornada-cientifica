package br.ufpr.jornadacientifica.artigo.dominio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "art_figura")
public class Figura {
    @Id private UUID id;
    @Column(name = "aluno_id", nullable = false) private UUID alunoId;
    @Column(name = "etapa_id", nullable = false) private UUID etapaId;
    @Column(name = "arquivo_id", nullable = false) private UUID arquivoId;
    @Column(nullable = false) private String legenda;
    private String fonte;
    @Column(nullable = false) private int ordem;
    @Column(name = "criado_em", nullable = false) private Instant criadaEm;

    protected Figura() { }

    public Figura(UUID alunoId, UUID etapaId, UUID arquivoId, String legenda, String fonte, int ordem) {
        this.id = UUID.randomUUID();
        this.alunoId = alunoId;
        this.etapaId = etapaId;
        this.arquivoId = arquivoId;
        this.legenda = legenda.trim();
        this.fonte = fonte == null || fonte.isBlank() ? null : fonte.trim();
        this.ordem = ordem;
        this.criadaEm = Instant.now();
    }

    public UUID getId() { return id; }
    public UUID getAlunoId() { return alunoId; }
    public UUID getEtapaId() { return etapaId; }
    public UUID getArquivoId() { return arquivoId; }
    public String getLegenda() { return legenda; }
    public String getFonte() { return fonte; }
    public int getOrdem() { return ordem; }
    public Instant getCriadaEm() { return criadaEm; }
}

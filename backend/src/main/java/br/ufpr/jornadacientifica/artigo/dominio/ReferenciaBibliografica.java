package br.ufpr.jornadacientifica.artigo.dominio;

import br.ufpr.jornadacientifica.artigo.api.NovaReferenciaBibliograficaRequest;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "art_referencia")
public class ReferenciaBibliografica {
    @Id private UUID id;
    @Column(name = "aluno_id", nullable = false) private UUID alunoId;
    @Column(nullable = false) private String titulo;
    @Column(nullable = false) private String autores;
    private Integer ano;
    private String veiculo;
    private String doi;
    @Column(name = "arquivo_id") private UUID arquivoId;
    @Column(name = "criado_em", nullable = false) private Instant criadoEm;

    protected ReferenciaBibliografica() { }

    public ReferenciaBibliografica(UUID alunoId, NovaReferenciaBibliograficaRequest request) {
        this.id = UUID.randomUUID();
        this.alunoId = alunoId;
        this.titulo = request.titulo().trim();
        this.autores = request.autores().trim();
        this.ano = request.ano();
        this.veiculo = request.veiculo();
        this.doi = request.doi();
        this.arquivoId = request.arquivoId();
        this.criadoEm = Instant.now();
    }

    public UUID getId() { return id; }
    public UUID getAlunoId() { return alunoId; }
    public String getTitulo() { return titulo; }
    public String getAutores() { return autores; }
    public Integer getAno() { return ano; }
    public String getVeiculo() { return veiculo; }
    public String getDoi() { return doi; }
    public UUID getArquivoId() { return arquivoId; }
    public Instant getCriadoEm() { return criadoEm; }
}

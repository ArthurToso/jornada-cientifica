package br.ufpr.jornadacientifica.submissao.dominio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Registro IMUTAVEL e versionado de uma producao do aluno para uma etapa. Nao existe
 * NENHUM metodo aqui alem de getters, de proposito — nao ha "mudar de estado" para uma
 * Submissao. Uma nova tentativa e sempre uma nova linha (numeroVersao = anterior + 1,
 * escopo do contador em (jornadaId, etapaId); ver
 * SubmissaoService.registrarSubmissao e a UNIQUE(jornada_id, etapa_id, numero_versao)
 * na migration, que blinda essa regra contra corrida de concorrencia).
 *
 * jornadaId e etapaId sao opacos: apontam para entidades do modulo jornada, sem
 * foreign key entre modulos — resolvidos via JornadaFacade quando necessario.
 */
@Entity
@Table(name = "sub_submissao")
public class Submissao {

    @Id
    private UUID id;

    @Column(name = "jornada_id", nullable = false)
    private UUID jornadaId;

    @Column(name = "etapa_id", nullable = false)
    private UUID etapaId;

    @Column(name = "numero_versao", nullable = false)
    private int numeroVersao;

    @Column(name = "conteudo", nullable = false)
    private String conteudo;

    @Column(name = "tamanho_caracteres", nullable = false)
    private int tamanhoCaracteres;

    @Column(name = "enviada_em", nullable = false)
    private Instant enviadaEm;

    @Column(name = "enviada_por", nullable = false)
    private UUID enviadaPor;

    protected Submissao() {
        // exigido pelo JPA
    }

    public Submissao(UUID jornadaId, UUID etapaId, int numeroVersao, String conteudo, UUID enviadaPor) {
        this.id = UUID.randomUUID();
        this.jornadaId = Objects.requireNonNull(jornadaId, "jornadaId e obrigatorio");
        this.etapaId = Objects.requireNonNull(etapaId, "etapaId e obrigatorio");
        this.numeroVersao = numeroVersao;
        this.conteudo = Objects.requireNonNull(conteudo, "conteudo e obrigatorio");
        this.tamanhoCaracteres = conteudo.length();
        this.enviadaEm = Instant.now();
        this.enviadaPor = Objects.requireNonNull(enviadaPor, "enviadaPor e obrigatorio");
    }

    public UUID getId() {
        return id;
    }

    public UUID getJornadaId() {
        return jornadaId;
    }

    public UUID getEtapaId() {
        return etapaId;
    }

    public int getNumeroVersao() {
        return numeroVersao;
    }

    public String getConteudo() {
        return conteudo;
    }

    public int getTamanhoCaracteres() {
        return tamanhoCaracteres;
    }

    public Instant getEnviadaEm() {
        return enviadaEm;
    }

    public UUID getEnviadaPor() {
        return enviadaPor;
    }
}

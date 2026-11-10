package br.ufpr.jornadacientifica.gamificacao.dominio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * O trecho da frase da jornada que o aluno ganha ao concluir uma fase (RF89, ADR-016).
 * Pode ser uma palavra ("Grandes") ou um trecho curto ("A ciência").
 *
 * Um por fase, igual para todos os alunos, e qualquer professor pode trocar (decisao de
 * 10/11/2026). faseId e um UUID do modulo jornada, sem foreign key.
 *
 * Diferente do Beneficio, o texto pode mudar mesmo depois de alunos terem concluido a
 * fase: o aluno ve sempre o texto atual, porque nada e copiado para ele.
 */
@Entity
@Table(name = "gam_trecho_da_frase")
public class TrechoDaFrase {

    public static final int TAMANHO_MAXIMO_DO_TEXTO = 40;

    @Id
    private UUID id;

    @Column(name = "fase_id", nullable = false)
    private UUID faseId;

    @Column(name = "texto", nullable = false)
    private String texto;

    @Column(name = "atualizado_em", nullable = false)
    private Instant atualizadoEm;

    protected TrechoDaFrase() {
        // exigido pelo JPA
    }

    public TrechoDaFrase(UUID faseId, String texto) {
        this.id = UUID.randomUUID();
        this.faseId = Objects.requireNonNull(faseId, "faseId e obrigatorio");
        this.texto = exigirTexto(texto);
        this.atualizadoEm = Instant.now();
    }

    public void trocarTexto(String novoTexto) {
        this.texto = exigirTexto(novoTexto);
        this.atualizadoEm = Instant.now();
    }

    /**
     * O limite vale para o texto ja sem os espacos das pontas: " ideias " tem 6
     * caracteres, nao 8.
     */
    private static String exigirTexto(String valor) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("texto e obrigatorio");
        }
        String limpo = valor.trim();
        if (limpo.length() > TAMANHO_MAXIMO_DO_TEXTO) {
            throw new IllegalArgumentException("texto passa de " + TAMANHO_MAXIMO_DO_TEXTO + " caracteres");
        }
        return limpo;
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

    public Instant getAtualizadoEm() {
        return atualizadoEm;
    }
}

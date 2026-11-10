package br.ufpr.jornadacientifica.gamificacao.dominio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Um emblema do catalogo (RF34, RF35). Configuravel em banco, como as fases.
 *
 * criterioFaseOrdem guarda a ORDEM da fase (1 a 5), e nao o id dela: o catalogo de
 * fases mora em {@code jornada} e este modulo nao pode guardar chave de outro modulo
 * (secao 5 do CLAUDE.md). A ordem e o que vem no FaseConcluidaEvent.
 */
@Entity
@Table(name = "gam_emblema")
public class Emblema {

    /** O tamanho de gam_emblema.nome na migration V11. */
    public static final int TAMANHO_MAXIMO_DO_NOME = 150;

    @Id
    private UUID id;

    @Column(name = "codigo", nullable = false)
    private String codigo;

    @Column(name = "nome", nullable = false)
    private String nome;

    @Column(name = "descricao", nullable = false)
    private String descricao;

    @Column(name = "icone", nullable = false)
    private String icone;

    @Column(name = "criterio_fase_ordem", nullable = false)
    private int criterioFaseOrdem;

    @Column(name = "ordem_exibicao", nullable = false)
    private int ordemExibicao;

    @Column(name = "criado_em", nullable = false)
    private Instant criadoEm;

    protected Emblema() {
        // exigido pelo JPA
    }

    public Emblema(
            String codigo, String nome, String descricao, String icone, int criterioFaseOrdem, int ordemExibicao) {
        this.id = UUID.randomUUID();
        this.codigo = Objects.requireNonNull(codigo, "codigo e obrigatorio");
        this.nome = Objects.requireNonNull(nome, "nome e obrigatorio");
        this.descricao = Objects.requireNonNull(descricao, "descricao e obrigatoria");
        this.icone = Objects.requireNonNull(icone, "icone e obrigatorio");
        this.criterioFaseOrdem = criterioFaseOrdem;
        this.ordemExibicao = ordemExibicao;
        this.criadoEm = Instant.now();
    }

    /**
     * Troca o nome do emblema (RF90). O nome do emblema e independente do nome da fase:
     * mudar um nao muda o outro. A imagem da medalha nao e daqui, e arte do frontend.
     */
    public void renomear(String novoNome) {
        if (novoNome == null || novoNome.isBlank()) {
            throw new IllegalArgumentException("nome e obrigatorio");
        }
        String limpo = novoNome.trim();
        if (limpo.length() > TAMANHO_MAXIMO_DO_NOME) {
            throw new IllegalArgumentException("nome passa de " + TAMANHO_MAXIMO_DO_NOME + " caracteres");
        }
        this.nome = limpo;
    }

    public UUID getId() {
        return id;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNome() {
        return nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public String getIcone() {
        return icone;
    }

    public int getCriterioFaseOrdem() {
        return criterioFaseOrdem;
    }

    public int getOrdemExibicao() {
        return ordemExibicao;
    }

    public Instant getCriadoEm() {
        return criadoEm;
    }
}

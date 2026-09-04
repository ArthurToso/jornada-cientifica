package br.ufpr.jornadacientifica.gamificacao.dominio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Uma linha do livro-razao do XP: "a jornada X ganhou N de XP por causa da etapa Y".
 *
 * ESTA ENTIDADE E A REGRA CRITICA. Reaprovar uma etapa ja aprovada nao pode conceder
 * XP de novo — e o que garante isso e a UNIQUE (jornada_id, origem, origem_id) da
 * migration V11, refletida aqui: existindo a linha, o credito ja aconteceu, ponto.
 *
 * O caminho alternativo seria confiar em quem publica o evento ("so publico na
 * primeira aprovacao"). Foi descartado: quem publica nao sabe o que este modulo ja
 * creditou, e um evento reentregue passaria batido. A memoria do que ja foi concedido
 * tem que morar aqui.
 *
 * jornadaId e origemId sao UUIDs opacos, sem foreign key: apontam para tabelas de
 * outros modulos (secao 5 do CLAUDE.md).
 */
@Entity
@Table(name = "gam_credito_xp")
public class CreditoXp {

    @Id
    private UUID id;

    @Column(name = "jornada_id", nullable = false)
    private UUID jornadaId;

    @Enumerated(EnumType.STRING)
    @Column(name = "origem", nullable = false)
    private OrigemDoXp origem;

    @Column(name = "origem_id", nullable = false)
    private UUID origemId;

    @Column(name = "xp", nullable = false)
    private int xp;

    @Column(name = "concedido_em", nullable = false)
    private Instant concedidoEm;

    protected CreditoXp() {
        // exigido pelo JPA
    }

    public CreditoXp(UUID jornadaId, OrigemDoXp origem, UUID origemId, int xp) {
        if (xp < 0) {
            throw new IllegalArgumentException("xp nao pode ser negativo: " + xp);
        }
        this.id = UUID.randomUUID();
        this.jornadaId = Objects.requireNonNull(jornadaId, "jornadaId e obrigatorio");
        this.origem = Objects.requireNonNull(origem, "origem e obrigatoria");
        this.origemId = Objects.requireNonNull(origemId, "origemId e obrigatorio");
        this.xp = xp;
        this.concedidoEm = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getJornadaId() {
        return jornadaId;
    }

    public OrigemDoXp getOrigem() {
        return origem;
    }

    public UUID getOrigemId() {
        return origemId;
    }

    public int getXp() {
        return xp;
    }

    public Instant getConcedidoEm() {
        return concedidoEm;
    }
}

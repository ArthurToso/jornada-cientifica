package br.ufpr.jornadacientifica.gamificacao.dominio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * O XP acumulado e o nivel atual de uma jornada.
 *
 * O total e derivavel somando gam_credito_xp, mas fica materializado nesta linha
 * porque toda tela do aluno le esse numero — a alternativa seria um SUM a cada
 * carregamento de tela. O livro-razao continua sendo a fonte da verdade: se um dia os
 * dois divergirem, e a soma dos creditos que manda.
 *
 * versaoOtimista e a coluna @Version do JPA: dois creditos concorrentes na mesma
 * jornada fazem o segundo falhar com ObjectOptimisticLockingFailureException em vez de
 * um sobrescrever o outro e o XP sumir.
 */
@Entity
@Table(name = "gam_pontuacao")
public class Pontuacao {

    @Id
    private UUID id;

    @Column(name = "jornada_id", nullable = false)
    private UUID jornadaId;

    @Column(name = "xp_total", nullable = false)
    private int xpTotal;

    @Column(name = "nivel_numero", nullable = false)
    private int nivelNumero;

    @Version
    @Column(name = "versao_otimista", nullable = false)
    private long versaoOtimista;

    @Column(name = "atualizada_em", nullable = false)
    private Instant atualizadaEm;

    protected Pontuacao() {
        // exigido pelo JPA
    }

    public Pontuacao(UUID jornadaId, TabelaDeNiveis tabelaDeNiveis) {
        this.id = UUID.randomUUID();
        this.jornadaId = Objects.requireNonNull(jornadaId, "jornadaId e obrigatorio");
        this.xpTotal = 0;
        this.nivelNumero = tabelaDeNiveis.primeiroNivel().getNumero();
        this.atualizadaEm = Instant.now();
    }

    /**
     * Soma o XP e reposiciona o nivel, devolvendo de qual para qual nivel o aluno foi.
     *
     * Este metodo NAO sabe se o credito e legitimo — ele so soma. Quem decide se
     * aquele XP ja foi concedido antes e o ConcessaoDeXpService, consultando o
     * livro-razao. E a mesma divisao de ProgressoEtapa.aprovar(), que muda o estado e
     * devolve se era a primeira vez, deixando a consequencia com quem chamou.
     */
    public SubidaDeNivel creditar(int xp, TabelaDeNiveis tabelaDeNiveis) {
        if (xp < 0) {
            throw new IllegalArgumentException("xp nao pode ser negativo: " + xp);
        }
        int nivelAnterior = this.nivelNumero;
        this.xpTotal += xp;
        this.nivelNumero = tabelaDeNiveis.nivelDe(this.xpTotal).getNumero();
        this.atualizadaEm = Instant.now();
        return new SubidaDeNivel(nivelAnterior, this.nivelNumero);
    }

    public UUID getId() {
        return id;
    }

    public UUID getJornadaId() {
        return jornadaId;
    }

    public int getXpTotal() {
        return xpTotal;
    }

    public int getNivelNumero() {
        return nivelNumero;
    }

    public long getVersaoOtimista() {
        return versaoOtimista;
    }

    public Instant getAtualizadaEm() {
        return atualizadaEm;
    }
}

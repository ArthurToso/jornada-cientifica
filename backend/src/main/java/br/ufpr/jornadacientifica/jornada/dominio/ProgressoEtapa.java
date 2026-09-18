package br.ufpr.jornadacientifica.jornada.dominio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Estado do aluno numa etapa especifica. A linha e criada de forma preguicosa — so
 * existe a partir do primeiro envio (ver ProgressoEtapaService.registrarEnvio, que faz
 * find-or-create). Ausencia de linha para um par (jornada, etapa) significa
 * NAO_INICIADA implicitamente.
 *
 * versaoOtimista e a coluna @Version do JPA (controle de concorrencia — a escrita
 * falha com ObjectOptimisticLockingFailureException se duas transacoes tentarem
 * atualizar a mesma linha ao mesmo tempo). E um conceito TOTALMENTE diferente do
 * numeroVersao de Submissao (que conta tentativas de envio do aluno) — nomes
 * diferentes de proposito para nunca confundir os dois.
 */
@Entity
@Table(name = "jrn_progresso_etapa")
public class ProgressoEtapa {

    @Id
    private UUID id;

    @Column(name = "jornada_id", nullable = false)
    private UUID jornadaId;

    @Column(name = "etapa_id", nullable = false)
    private UUID etapaId;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false)
    private EstadoProgressoEtapa estado;

    @Column(name = "xp_concedido", nullable = false)
    private boolean xpConcedido;

    @Version
    @Column(name = "versao_otimista", nullable = false)
    private long versaoOtimista;

    @Column(name = "iniciada_em")
    private Instant iniciadaEm;

    @Column(name = "atualizada_em", nullable = false)
    private Instant atualizadaEm;

    protected ProgressoEtapa() {
        // exigido pelo JPA
    }

    public ProgressoEtapa(UUID jornadaId, UUID etapaId) {
        this.id = UUID.randomUUID();
        this.jornadaId = Objects.requireNonNull(jornadaId, "jornadaId e obrigatorio");
        this.etapaId = Objects.requireNonNull(etapaId, "etapaId e obrigatorio");
        this.estado = EstadoProgressoEtapa.NAO_INICIADA;
        this.xpConcedido = false;
        this.iniciadaEm = null;
        this.atualizadaEm = Instant.now();
    }

    /**
     * Registra um envio de submissao. Sem pre-condicao de estado de origem: e valido
     * partindo de qualquer um dos 5 estados, inclusive EM_ANALISE (aluno reenviando
     * enquanto o professor ainda nao avaliou) e APROVADA (regra 3 — reenvio depois de
     * aprovado volta pra analise, sem remover o XP ja concedido). Sempre termina em
     * EM_ANALISE.
     */
    public void registrarEnvio() {
        if (this.iniciadaEm == null) {
            this.iniciadaEm = Instant.now();
        }
        this.estado = EstadoProgressoEtapa.EM_ANALISE;
        this.atualizadaEm = Instant.now();
    }

    /**
     * Aprova a etapa. Exige estado atual EM_ANALISE. Retorna true se esta foi a
     * PRIMEIRA aprovacao desta etapa (controle de xpConcedido) — o chamador usa esse
     * retorno para decidir se credita XP na Jornada; XP nunca e concedido duas vezes
     * para a mesma etapa, mesmo em reaprovacoes (regra 3).
     */
    public boolean aprovar() {
        if (this.estado != EstadoProgressoEtapa.EM_ANALISE) {
            throw new TransicaoInvalidaException(
                    "So e possivel aprovar uma etapa que esta EM_ANALISE (estado atual: " + this.estado + ").");
        }
        this.estado = EstadoProgressoEtapa.APROVADA;
        boolean primeiraAprovacao = !this.xpConcedido;
        this.xpConcedido = true;
        this.atualizadaEm = Instant.now();
        return primeiraAprovacao;
    }

    /**
     * Solicita revisao da etapa. Exige estado atual EM_ANALISE.
     */
    public void solicitarRevisao() {
        if (this.estado != EstadoProgressoEtapa.EM_ANALISE) {
            throw new TransicaoInvalidaException(
                    "So e possivel solicitar revisao de uma etapa que esta EM_ANALISE (estado atual: "
                            + this.estado + ").");
        }
        this.estado = EstadoProgressoEtapa.REVISAO_NECESSARIA;
        this.atualizadaEm = Instant.now();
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

    public EstadoProgressoEtapa getEstado() {
        return estado;
    }

    public boolean isXpConcedido() {
        return xpConcedido;
    }

    /**
     * Esta etapa ja foi aprovada ao menos uma vez — mesmo que agora esteja de volta em
     * EM_ANALISE porque o aluno reenviou depois de aprovado (regra 3).
     *
     * E a mesma marca de xpConcedido, com outro nome: ela nasce false, vira true na
     * primeira aprovacao e nunca volta atras, justamente porque XP concedido nao e
     * removido. Serve para responder "esta fase ja esteve completa?" sem precisar de
     * coluna nova (ver SequenciaDeEtapas.todasAsObrigatoriasJaAprovadas).
     *
     * O nome existe para a regra de desbloqueio nao ficar perguntando por XP quando o
     * que ela quer saber e sobre aprovacao.
     */
    public boolean jaFoiAprovadaAlgumaVez() {
        return xpConcedido;
    }

    public long getVersaoOtimista() {
        return versaoOtimista;
    }

    public Instant getIniciadaEm() {
        return iniciadaEm;
    }

    public Instant getAtualizadaEm() {
        return atualizadaEm;
    }
}

package br.ufpr.jornadacientifica.jornada.dominio;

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
 * Unidade avaliavel dentro de uma fase. Esta semana a Fase 1 tem uma unica etapa
 * ("Titulo do artigo"), mas uma fase pode ter N etapas.
 *
 * faseId e um UUID cru, nao um @ManyToOne pra Fase: mesmo estando no mesmo modulo (a
 * tabela TEM foreign key de verdade, ver migration), evito a associacao JPA de
 * proposito — sem ela nao existe risco de lazy loading disparando uma query extra sem
 * eu perceber. Toda leitura de Fase a partir de uma Etapa e uma busca explicita via
 * FaseRepository, do mesmo jeito que uma referencia entre modulos diferentes seria.
 */
@Entity
@Table(name = "jrn_etapa")
public class Etapa {

    /**
     * Limite das dicas que o professor escreve (JC0134). A coluna e TEXT e nao limita
     * nada; o numero e uma trava para o quadro do aluno continuar sendo uma dica, e nao
     * um segundo enunciado. As dicas do seed tem menos de 300 caracteres.
     */
    public static final int TAMANHO_MAXIMO_DAS_DICAS = 2000;

    @Id
    private UUID id;

    @Column(name = "fase_id", nullable = false)
    private UUID faseId;

    @Column(name = "ordem", nullable = false)
    private int ordem;

    @Column(name = "nome", nullable = false)
    private String nome;

    @Column(name = "enunciado", nullable = false)
    private String enunciado;

    @Column(name = "dicas")
    private String dicas;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_producao", nullable = false)
    private TipoProducao tipoProducao;

    @Column(name = "tamanho_minimo")
    private Integer tamanhoMinimo;

    @Column(name = "tamanho_maximo")
    private Integer tamanhoMaximo;

    @Column(name = "xp_conclusao", nullable = false)
    private int xpConclusao;

    /**
     * Uma etapa opcional nao entra na conta de "fase concluida" (RF34). Toda etapa
     * nasce obrigatoria e nao ha, hoje, caminho para marcar uma como opcional — a
     * coluna existe (migration V12) para quando a tela do professor permitir isso.
     */
    @Column(name = "obrigatoria", nullable = false)
    private boolean obrigatoria;

    @Column(name = "criado_em", nullable = false)
    private Instant criadoEm;

    protected Etapa() {
        // exigido pelo JPA
    }

    public Etapa(
            UUID faseId,
            int ordem,
            String nome,
            String enunciado,
            String dicas,
            TipoProducao tipoProducao,
            Integer tamanhoMinimo,
            Integer tamanhoMaximo,
            int xpConclusao) {
        this.id = UUID.randomUUID();
        this.faseId = Objects.requireNonNull(faseId, "faseId e obrigatorio");
        this.ordem = ordem;
        this.nome = Objects.requireNonNull(nome, "nome e obrigatorio");
        this.enunciado = Objects.requireNonNull(enunciado, "enunciado e obrigatorio");
        this.dicas = dicas;
        this.tipoProducao = Objects.requireNonNull(tipoProducao, "tipoProducao e obrigatorio");
        this.tamanhoMinimo = tamanhoMinimo;
        this.tamanhoMaximo = tamanhoMaximo;
        this.xpConclusao = xpConclusao;
        this.obrigatoria = true;
        this.criadoEm = Instant.now();
    }

    /** Troca o nome da etapa (RF90). Mesma regra e mesmo efeito de Fase.renomear. */
    public void renomear(String novoNome) {
        this.nome = NomeDoCatalogo.exigir(novoNome);
    }

    /**
     * Troca as dicas da etapa, escritas pelo professor (RF22, JC0134).
     *
     * Dica em branco vira null de proposito: e o null que faz a tela do aluno esconder o
     * quadro "Dicas para esta produção". Assim o professor tira o quadro apagando o texto,
     * sem precisar de um botao "remover".
     *
     * O limite vale para o texto ja sem os espacos das pontas, como no nome.
     *
     * @throws IllegalArgumentException se o texto passar de {@link #TAMANHO_MAXIMO_DAS_DICAS}
     */
    public void alterarDicas(String novasDicas) {
        if (novasDicas == null || novasDicas.isBlank()) {
            this.dicas = null;
            return;
        }
        String limpo = novasDicas.trim();
        if (limpo.length() > TAMANHO_MAXIMO_DAS_DICAS) {
            throw new IllegalArgumentException("dicas passam de " + TAMANHO_MAXIMO_DAS_DICAS + " caracteres");
        }
        this.dicas = limpo;
    }

    public UUID getId() {
        return id;
    }

    public UUID getFaseId() {
        return faseId;
    }

    public int getOrdem() {
        return ordem;
    }

    public String getNome() {
        return nome;
    }

    public String getEnunciado() {
        return enunciado;
    }

    public String getDicas() {
        return dicas;
    }

    public TipoProducao getTipoProducao() {
        return tipoProducao;
    }

    public Integer getTamanhoMinimo() {
        return tamanhoMinimo;
    }

    public Integer getTamanhoMaximo() {
        return tamanhoMaximo;
    }

    public int getXpConclusao() {
        return xpConclusao;
    }

    public boolean isObrigatoria() {
        return obrigatoria;
    }

    public Instant getCriadoEm() {
        return criadoEm;
    }
}

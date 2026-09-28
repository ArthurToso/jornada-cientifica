package br.ufpr.jornadacientifica.gamificacao.dominio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Um beneficio que o professor oferece a quem concluir uma fase (RF76, ADR-009): um
 * ponto extra, uma orientacao individual. E uma recompensa, mas no codigo se chama
 * Beneficio porque "Recompensa" ja e XP, emblema e nivel no glossario.
 *
 * Pertence ao professor e vale para todos os alunos dele, em qualquer turma. professorId,
 * faseId e anexoId sao UUIDs de outros modulos, sem foreign key.
 *
 * Nesta versao (JC0080) tudo pode ser editado: nada foi concedido ainda. A partir da
 * JC0081, um beneficio concedido a alguem so pode ser desativado — o aluno precisa
 * continuar vendo exatamente o que ganhou.
 */
@Entity
@Table(name = "gam_beneficio")
public class Beneficio {

    public static final int TAMANHO_MAXIMO_DO_TITULO = 150;
    public static final int TAMANHO_MAXIMO_DA_DESCRICAO = 2000;

    @Id
    private UUID id;

    @Column(name = "professor_id", nullable = false)
    private UUID professorId;

    @Column(name = "fase_id", nullable = false)
    private UUID faseId;

    @Column(name = "titulo", nullable = false)
    private String titulo;

    @Column(name = "descricao", nullable = false)
    private String descricao;

    /** Nulo quando o beneficio nao tem anexo. */
    @Column(name = "anexo_id")
    private UUID anexoId;

    @Column(name = "ativo", nullable = false)
    private boolean ativo;

    /** O aluno que ganhou ve o botao "Agendar pelo WhatsApp" (JC0088, RF84). */
    @Column(name = "resgate_por_whatsapp", nullable = false)
    private boolean resgatePorWhatsapp;

    @Column(name = "criado_em", nullable = false)
    private Instant criadoEm;

    @Column(name = "atualizado_em", nullable = false)
    private Instant atualizadoEm;

    protected Beneficio() {
        // exigido pelo JPA
    }

    /** Nasce ativo e sem anexo: o anexo sobe depois, por rota propria. */
    public Beneficio(UUID professorId, UUID faseId, String titulo, String descricao) {
        this.id = UUID.randomUUID();
        this.professorId = Objects.requireNonNull(professorId, "professorId e obrigatorio");
        this.faseId = Objects.requireNonNull(faseId, "faseId e obrigatorio");
        this.titulo = exigirTexto(titulo, "titulo", TAMANHO_MAXIMO_DO_TITULO);
        this.descricao = exigirTexto(descricao, "descricao", TAMANHO_MAXIMO_DA_DESCRICAO);
        this.anexoId = null;
        this.ativo = true;
        this.resgatePorWhatsapp = false;
        Instant agora = Instant.now();
        this.criadoEm = agora;
        this.atualizadoEm = agora;
    }

    public void editar(UUID faseId, String titulo, String descricao) {
        this.faseId = Objects.requireNonNull(faseId, "faseId e obrigatorio");
        this.titulo = exigirTexto(titulo, "titulo", TAMANHO_MAXIMO_DO_TITULO);
        this.descricao = exigirTexto(descricao, "descricao", TAMANHO_MAXIMO_DA_DESCRICAO);
        this.atualizadoEm = Instant.now();
    }

    /** Para as concessoes novas. Quem ja recebeu continua com o beneficio (regra 2). */
    public void desativar() {
        this.ativo = false;
        this.atualizadoEm = Instant.now();
    }

    /** Volta a valer so para as concessoes novas (decisao de 28/09/2026). */
    public void reativar() {
        this.ativo = true;
        this.atualizadoEm = Instant.now();
    }

    /**
     * Troca o anexo e devolve o anterior, para quem chamou apaga-lo do modulo arquivo.
     * Devolve nulo se nao havia anexo.
     */
    public UUID trocarAnexo(UUID novoAnexoId) {
        UUID anterior = this.anexoId;
        this.anexoId = Objects.requireNonNull(novoAnexoId, "novoAnexoId e obrigatorio");
        this.atualizadoEm = Instant.now();
        return anterior;
    }

    /** Tira o anexo e devolve o id dele (ou nulo), pelo mesmo motivo de trocarAnexo. */
    public UUID removerAnexo() {
        UUID anterior = this.anexoId;
        this.anexoId = null;
        this.atualizadoEm = Instant.now();
        return anterior;
    }

    /**
     * Liga e desliga o resgate pelo WhatsApp. Pode mudar sempre, mesmo depois da primeira
     * concessao (decisao de 28/09/2026): muda so como o aluno combina o resgate, nao o que
     * ele ganhou. Por isso nao passa pela regra de "concedido nao se edita".
     */
    public void ligarResgatePorWhatsapp() {
        this.resgatePorWhatsapp = true;
        this.atualizadoEm = Instant.now();
    }

    public void desligarResgatePorWhatsapp() {
        this.resgatePorWhatsapp = false;
        this.atualizadoEm = Instant.now();
    }

    public boolean pertenceAo(UUID professorId) {
        return this.professorId.equals(professorId);
    }

    private static String exigirTexto(String valor, String campo, int tamanhoMaximo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(campo + " e obrigatorio");
        }
        String limpo = valor.trim();
        if (limpo.length() > tamanhoMaximo) {
            throw new IllegalArgumentException(campo + " passa de " + tamanhoMaximo + " caracteres");
        }
        return limpo;
    }

    public UUID getId() {
        return id;
    }

    public UUID getProfessorId() {
        return professorId;
    }

    public UUID getFaseId() {
        return faseId;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getDescricao() {
        return descricao;
    }

    public UUID getAnexoId() {
        return anexoId;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public boolean isResgatePorWhatsapp() {
        return resgatePorWhatsapp;
    }

    public Instant getCriadoEm() {
        return criadoEm;
    }

    public Instant getAtualizadoEm() {
        return atualizadoEm;
    }
}

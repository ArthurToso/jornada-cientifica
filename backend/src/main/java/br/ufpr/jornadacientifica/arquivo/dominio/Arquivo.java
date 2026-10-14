package br.ufpr.jornadacientifica.arquivo.dominio;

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
 * Metadado de um arquivo enviado. O conteudo em si NAO fica no banco: e gravado no
 * filesystem local e a linha guarda so o caminho (decisao provisoria desta semana —
 * nao sobrevive a um deploy com filesystem efemero, mas atende a demonstracao).
 *
 * enviadoPor e opaco: aponta pro Usuario de identidade, sem FK entre modulos.
 *
 * origem decide quem baixa e se pode ser excluido — ver OrigemArquivo.
 */
@Entity
@Table(name = "arq_arquivo")
public class Arquivo {

    @Id
    private UUID id;

    @Column(name = "nome_original", nullable = false)
    private String nomeOriginal;

    /**
     * Nome do arquivo dentro da pasta configurada (jornada.arquivos.diretorio), e nao o
     * caminho absoluto: e o UUID do registro. Ate a V46 era o caminho absoluto, o que
     * prendia o backup a uma maquina so (JC0051).
     */
    @Column(name = "caminho_armazenamento", nullable = false)
    private String caminhoArmazenamento;

    @Column(name = "tipo_conteudo", nullable = false)
    private String tipoConteudo;

    @Column(name = "tamanho_bytes", nullable = false)
    private long tamanhoBytes;

    @Column(name = "enviado_por", nullable = false)
    private UUID enviadoPor;

    /** STRING e nao ORDINAL: o banco guarda o nome, e o CHECK da V10 espera o nome. */
    @Enumerated(EnumType.STRING)
    @Column(name = "origem", nullable = false)
    private OrigemArquivo origem;

    @Column(name = "enviado_em", nullable = false)
    private Instant enviadoEm;

    protected Arquivo() {
        // exigido pelo JPA
    }

    /**
     * Diferente das outras entidades do projeto, o id vem de fora em vez de ser gerado
     * aqui: o nome do arquivo no disco E o id, entao quem grava precisa conhece-lo
     * antes de montar o caminho. Continua sendo um UUID gerado na aplicacao.
     */
    public Arquivo(
            UUID id,
            String nomeOriginal,
            String caminhoArmazenamento,
            String tipoConteudo,
            long tamanhoBytes,
            UUID enviadoPor,
            OrigemArquivo origem) {
        this.id = Objects.requireNonNull(id, "id e obrigatorio");
        this.nomeOriginal = Objects.requireNonNull(nomeOriginal, "nomeOriginal e obrigatorio");
        this.caminhoArmazenamento = Objects.requireNonNull(caminhoArmazenamento, "caminhoArmazenamento e obrigatorio");
        this.tipoConteudo = Objects.requireNonNull(tipoConteudo, "tipoConteudo e obrigatorio");
        this.tamanhoBytes = tamanhoBytes;
        this.enviadoPor = Objects.requireNonNull(enviadoPor, "enviadoPor e obrigatorio");
        this.origem = Objects.requireNonNull(origem, "origem e obrigatoria");
        this.enviadoEm = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public String getNomeOriginal() {
        return nomeOriginal;
    }

    public String getCaminhoArmazenamento() {
        return caminhoArmazenamento;
    }

    public String getTipoConteudo() {
        return tipoConteudo;
    }

    public long getTamanhoBytes() {
        return tamanhoBytes;
    }

    public UUID getEnviadoPor() {
        return enviadoPor;
    }

    public OrigemArquivo getOrigem() {
        return origem;
    }

    /**
     * Producao entregue pelo aluno nao se apaga: ela faz parte de uma submissao, e
     * submissao e historico permanente (regra 2). Material do professor (anexo de
     * orientacao ou de beneficio), sim.
     */
    public boolean podeSerExcluido() {
        if (origem == OrigemArquivo.FOTO_PERFIL) {
            return true;
        }
        return ehMaterialDoProfessor();
    }

    /**
     * Quem pode baixar pelo endpoint generico. Anexos de orientacao e beneficio
     * sao abertos a autenticados. Biblioteca usa o endpoint de Material, que verifica
     * visibilidade antes de abrir o arquivo. Producao de aluno e privada: so o
     * proprio autor e um professor que tenha esse aluno em alguma turma dele.
     *
     * Ate a Fase 2 o segundo parametro era so {@code ehProfessor} — qualquer professor
     * baixava qualquer PDF, simplificacao documentada no ADR-003, 3.b. Agora ele exige
     * o vinculo ja resolvido.
     *
     * Quem resolve o vinculo e ArquivoService, e nao este metodo: entidade nao chama
     * Facade. Manter a decisao aqui como funcao pura e o que deixa a regra testavel
     * sem subir o Spring.
     */
    public boolean podeSerBaixadoPor(UUID usuarioId, boolean ehProfessorDoAutor) {
        // A Biblioteca verifica a visibilidade pelo material, nao pelo arquivo isolado.
        if (origem == OrigemArquivo.MATERIAL_BIBLIOTECA) {
            return false;
        }
        // Foto de perfil: qualquer autenticado ve (decisao de 14/10/2026).
        if (origem == OrigemArquivo.FOTO_PERFIL) {
            return true;
        }
        if (ehMaterialDoProfessor()) {
            return true;
        }
        if (ehProfessorDoAutor) {
            return true;
        }
        return enviadoPor.equals(usuarioId);
    }

    /** Materiais publicados pelo professor tem as mesmas regras de download e exclusao. */
    private boolean ehMaterialDoProfessor() {
        return origem == OrigemArquivo.ANEXO_ORIENTACAO
                || origem == OrigemArquivo.ANEXO_BENEFICIO
                || origem == OrigemArquivo.MATERIAL_BIBLIOTECA;
    }

    public Instant getEnviadoEm() {
        return enviadoEm;
    }
}

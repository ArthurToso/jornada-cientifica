package br.ufpr.jornadacientifica.submissao.dominio;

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
 * Registro IMUTAVEL e versionado de uma producao do aluno para uma etapa. Nao existe
 * NENHUM metodo aqui alem de getters, de proposito — nao ha "mudar de estado" para uma
 * Submissao. Uma nova tentativa e sempre uma nova linha (numeroVersao = anterior + 1,
 * escopo do contador em (jornadaId, etapaId); ver
 * SubmissaoService.registrarSubmissao e a UNIQUE(jornada_id, etapa_id, numero_versao)
 * na migration, que blinda essa regra contra corrida de concorrencia).
 *
 * jornadaId e etapaId sao opacos: apontam para entidades do modulo jornada, sem
 * foreign key entre modulos — resolvidos via JornadaFacade quando necessario.
 *
 * <p><b>Quatro formas de producao.</b> A criacao passa por uma das fabricas estaticas,
 * e nao por construtor publico, porque elas nao preenchem os mesmos campos nem
 * calculam o tamanho do mesmo jeito:
 *
 * <ul>
 *   <li>{@link #deTextoCurto} e {@link #deTextoRico} — a producao e o texto de
 *       {@code conteudo};
 *   <li>{@link #deArtigoFinal} — {@code conteudo} e o JSON com as secoes do artigo;
 *   <li>{@link #deArquivos} — a producao sao os PDFs, gravados em
 *       {@link ArquivoDaSubmissao}, e {@code conteudo} fica nulo.
 * </ul>
 *
 * Com construtores sobrecarregados a diferenca ficaria so na quantidade de parametros,
 * e quem lesse a chamada nao saberia qual dos casos estava vendo.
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

    /**
     * STRING e nao ORDINAL: o banco guarda 'TEXTO_CURTO', nao 0. Com ORDINAL,
     * reordenar as constantes do enum reinterpretaria silenciosamente todas as linhas
     * ja gravadas — e o CHECK da migration tambem espera o nome.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "formato", nullable = false)
    private FormatoConteudo formato;

    /** Nulo quando o formato e ARQUIVOS: ali a producao sao os arquivos. */
    @Column(name = "conteudo")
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

    private Submissao(
            UUID jornadaId,
            UUID etapaId,
            int numeroVersao,
            FormatoConteudo formato,
            String conteudo,
            int tamanhoCaracteres,
            UUID enviadaPor) {
        this.id = UUID.randomUUID();
        this.jornadaId = Objects.requireNonNull(jornadaId, "jornadaId e obrigatorio");
        this.etapaId = Objects.requireNonNull(etapaId, "etapaId e obrigatorio");
        this.numeroVersao = numeroVersao;
        this.formato = Objects.requireNonNull(formato, "formato e obrigatorio");
        this.conteudo = conteudo;
        this.tamanhoCaracteres = tamanhoCaracteres;
        this.enviadaEm = Instant.now();
        this.enviadaPor = Objects.requireNonNull(enviadaPor, "enviadaPor e obrigatorio");
    }

    /** Submissao cuja producao e texto simples: o conteudo E o que o aluno digitou. */
    public static Submissao deTextoCurto(
            UUID jornadaId, UUID etapaId, int numeroVersao, String conteudo, UUID enviadaPor) {
        Objects.requireNonNull(conteudo, "conteudo e obrigatorio");
        return new Submissao(
                jornadaId,
                etapaId,
                numeroVersao,
                FormatoConteudo.TEXTO_CURTO,
                conteudo,
                conteudo.length(),
                enviadaPor);
    }

    /**
     * Submissao cuja producao e texto formatado: o conteudo e o Delta do Quill (JSON).
     *
     * tamanhoDoTextoSimples vem de fora, e nao de conteudo.length(), porque o
     * comprimento do JSON nao tem relacao com o quanto o aluno escreveu — contaria
     * chaves, aspas e nomes de atributo, e os limites configurados na etapa virariam
     * ficcao. Quem calcula e ConteudoRico.extrairTextoSimples, chamado pela service;
     * a entidade nao interpreta Delta.
     */
    public static Submissao deTextoRico(
            UUID jornadaId,
            UUID etapaId,
            int numeroVersao,
            String deltaJson,
            int tamanhoDoTextoSimples,
            UUID enviadaPor) {
        Objects.requireNonNull(deltaJson, "conteudo e obrigatorio");
        return new Submissao(
                jornadaId,
                etapaId,
                numeroVersao,
                FormatoConteudo.TEXTO_RICO,
                deltaJson,
                tamanhoDoTextoSimples,
                enviadaPor);
    }

    /**
     * Submissao cuja producao e o artigo final inteiro: o conteudo e o JSON das secoes
     * (ver ConteudoArtigoFinal). JC0066.
     *
     * tamanhoDoTextoSimples e a soma do texto de todas as secoes, pelo mesmo motivo de
     * deTextoRico: o comprimento do JSON nao diz quanto o aluno escreveu.
     */
    public static Submissao deArtigoFinal(
            UUID jornadaId,
            UUID etapaId,
            int numeroVersao,
            String secoesJson,
            int tamanhoDoTextoSimples,
            UUID enviadaPor) {
        Objects.requireNonNull(secoesJson, "conteudo e obrigatorio");
        return new Submissao(
                jornadaId,
                etapaId,
                numeroVersao,
                FormatoConteudo.ARTIGO_FINAL,
                secoesJson,
                tamanhoDoTextoSimples,
                enviadaPor);
    }

    /**
     * Submissao cuja producao sao arquivos. Nasce sem conteudo e com tamanho zero — os
     * PDFs sao gravados logo em seguida, como linhas de ArquivoDaSubmissao apontando
     * para o id desta submissao.
     *
     * Ela existe por um instante sem nenhum arquivo associado, mas nunca e observada
     * assim: a submissao e os arquivos dela sao gravados na mesma transacao
     * (SubmissaoService.registrarSubmissaoDeArquivos).
     */
    public static Submissao deArquivos(UUID jornadaId, UUID etapaId, int numeroVersao, UUID enviadaPor) {
        return new Submissao(
                jornadaId, etapaId, numeroVersao, FormatoConteudo.ARQUIVOS, null, 0, enviadaPor);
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

    public FormatoConteudo getFormato() {
        return formato;
    }

    /** Nulo quando o formato e ARQUIVOS. */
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

package br.ufpr.jornadacientifica.submissao.dominio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Um arquivo que faz parte de uma submissao do tipo ARQUIVOS. Uma submissao tem tres ou
 * mais (o minimo vem da configuracao da etapa).
 *
 * Mesma forma de {@code jornada.dominio.AnexoDaOrientacao}: arquivoId e uma referencia
 * opaca ao modulo {@code arquivo} — guardamos so o UUID, sem foreign key, e o metadado
 * (nome, tipo, tamanho) e resolvido pela ArquivoFacade na hora de montar a resposta.
 *
 * ordem preserva a sequencia em que o aluno enviou os PDFs, para o professor ver a
 * lista sempre igual em vez de na ordem que o banco resolver devolver.
 *
 * Nao ha metodo de mudanca de estado nem exclusao: isto e parte de uma submissao, que e
 * imutavel (regra 1) e permanente (regra 2).
 */
@Entity
@Table(name = "sub_submissao_arquivo")
public class ArquivoDaSubmissao {

    @Id
    private UUID id;

    @Column(name = "submissao_id", nullable = false)
    private UUID submissaoId;

    @Column(name = "arquivo_id", nullable = false)
    private UUID arquivoId;

    @Column(name = "ordem", nullable = false)
    private int ordem;

    @Column(name = "anexado_em", nullable = false)
    private Instant anexadoEm;

    protected ArquivoDaSubmissao() {
        // exigido pelo JPA
    }

    public ArquivoDaSubmissao(UUID submissaoId, UUID arquivoId, int ordem) {
        this.id = UUID.randomUUID();
        this.submissaoId = Objects.requireNonNull(submissaoId, "submissaoId e obrigatorio");
        this.arquivoId = Objects.requireNonNull(arquivoId, "arquivoId e obrigatorio");
        this.ordem = ordem;
        this.anexadoEm = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getSubmissaoId() {
        return submissaoId;
    }

    public UUID getArquivoId() {
        return arquivoId;
    }

    public int getOrdem() {
        return ordem;
    }

    public Instant getAnexadoEm() {
        return anexadoEm;
    }
}

package br.ufpr.jornadacientifica.arquivo.dominio;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * As duas regras que dependem da origem do arquivo: quem baixa e o que pode ser
 * excluido. Sao opostas nos dois casos, e por isso valem um teste explicito.
 */
class ArquivoTest {

    private final UUID autor = UUID.randomUUID();
    private final UUID outroUsuario = UUID.randomUUID();

    private Arquivo arquivoCom(OrigemArquivo origem) {
        return new Arquivo(
                UUID.randomUUID(), "artigo.pdf", "/tmp/artigo", "application/pdf", 1024L, autor, origem);
    }

    /** Regra 2: producao entregue faz parte do historico, e historico nao se apaga. */
    @Test
    void producaoDeAlunoNaoPodeSerExcluida() {
        assertThat(arquivoCom(OrigemArquivo.PRODUCAO_ALUNO).podeSerExcluido()).isFalse();
    }

    @Test
    void anexoDeOrientacaoPodeSerExcluido() {
        assertThat(arquivoCom(OrigemArquivo.ANEXO_ORIENTACAO).podeSerExcluido()).isTrue();
    }

    /** Anexo de orientacao e material de curso: aberto a qualquer autenticado. */
    @Test
    void anexoDeOrientacaoPodeSerBaixadoPorQualquerUm() {
        Arquivo anexo = arquivoCom(OrigemArquivo.ANEXO_ORIENTACAO);

        assertThat(anexo.podeSerBaixadoPor(outroUsuario, false)).isTrue();
        assertThat(anexo.podeSerBaixadoPor(autor, false)).isTrue();
    }

    /** Regra 6: o aluno so enxerga a propria jornada — inclusive os proprios PDFs. */
    @Test
    void producaoDeAlunoSoPodeSerBaixadaPeloAutorOuPorProfessor() {
        Arquivo producao = arquivoCom(OrigemArquivo.PRODUCAO_ALUNO);

        assertThat(producao.podeSerBaixadoPor(autor, false)).isTrue();
        assertThat(producao.podeSerBaixadoPor(outroUsuario, true)).isTrue();
        assertThat(producao.podeSerBaixadoPor(outroUsuario, false)).isFalse();
    }
}

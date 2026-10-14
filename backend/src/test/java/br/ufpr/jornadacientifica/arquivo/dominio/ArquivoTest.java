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

    /** Anexo de beneficio (ADR-009 secao 4): as mesmas regras do anexo de orientacao. */
    @Test
    void anexoDeBeneficioSegueAsRegrasDoMaterialDoProfessor() {
        Arquivo anexo = arquivoCom(OrigemArquivo.ANEXO_BENEFICIO);

        assertThat(anexo.podeSerExcluido()).isTrue();
        assertThat(anexo.podeSerBaixadoPor(outroUsuario, false)).isTrue();
    }

    @Test
    void materialDaBibliotecaSoPodeSerBaixadoPeloEndpointQueVerificaVisibilidade() {
        Arquivo material = arquivoCom(OrigemArquivo.MATERIAL_BIBLIOTECA);

        assertThat(material.podeSerExcluido()).isTrue();
        assertThat(material.podeSerBaixadoPor(outroUsuario, false)).isFalse();
        assertThat(material.podeSerBaixadoPor(autor, false)).isFalse();
    }

    /** Regra 6: o aluno so enxerga a propria jornada — inclusive os proprios PDFs. */
    @Test
    void producaoDeAlunoSoPodeSerBaixadaPeloAutorOuPorProfessorDele() {
        Arquivo producao = arquivoCom(OrigemArquivo.PRODUCAO_ALUNO);

        assertThat(producao.podeSerBaixadoPor(autor, false)).isTrue();
        assertThat(producao.podeSerBaixadoPor(outroUsuario, true)).isTrue();
        assertThat(producao.podeSerBaixadoPor(outroUsuario, false)).isFalse();
    }

    /**
     * O caso que a Fase 2 deixou aberto e o modulo `turma` fechou: professor SEM
     * vinculo com o autor nao baixa. Aqui o segundo parametro ja chega resolvido —
     * quem pergunta a TurmaFacade e o ArquivoService, nao a entidade.
     */
    @Test
    void professorDeOutraTurmaNaoBaixaProducaoDeAluno() {
        Arquivo producao = arquivoCom(OrigemArquivo.PRODUCAO_ALUNO);

        assertThat(producao.podeSerBaixadoPor(outroUsuario, false)).isFalse();
    }

    // --- foto de perfil (JC0064) -----------------------------------------------

    @Test
    void fotoDePerfilQualquerAutenticadoVe() {
        Arquivo foto = new Arquivo(
                UUID.randomUUID(), "eu.png", "x", "image/png", 10L, UUID.randomUUID(), OrigemArquivo.FOTO_PERFIL);

        assertThat(foto.podeSerBaixadoPor(UUID.randomUUID(), false)).isTrue();
    }

    @Test
    void fotoDePerfilPodeSerExcluidaParaATroca() {
        Arquivo foto = new Arquivo(
                UUID.randomUUID(), "eu.png", "x", "image/png", 10L, UUID.randomUUID(), OrigemArquivo.FOTO_PERFIL);

        assertThat(foto.podeSerExcluido()).isTrue();
    }
}

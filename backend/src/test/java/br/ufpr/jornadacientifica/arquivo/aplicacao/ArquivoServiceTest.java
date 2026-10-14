package br.ufpr.jornadacientifica.arquivo.aplicacao;

import br.ufpr.jornadacientifica.arquivo.dominio.Arquivo;
import br.ufpr.jornadacientifica.arquivo.dominio.OrigemArquivo;
import br.ufpr.jornadacientifica.arquivo.infra.ArquivoRepository;
import br.ufpr.jornadacientifica.turma.TurmaFacade;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.ArgumentCaptor;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;

/**
 * A autorizacao de download depois que o modulo `turma` existe.
 *
 * ArquivoTest cobre a decisao pura da entidade; este cobre o pedaco que a entidade
 * nao tem como fazer — perguntar a TurmaFacade se aquele professor tem aquele aluno.
 * E o fechamento da simplificacao registrada no ADR-003, 3.b.
 */
class ArquivoServiceTest {

    @TempDir
    private Path diretorioTemporario;

    private final ArquivoRepository arquivoRepository = mock(ArquivoRepository.class);
    private final TurmaFacade turmaFacade = mock(TurmaFacade.class);

    private final ArquivoService arquivoService =
            new ArquivoService(arquivoRepository, turmaFacade, "dados/arquivos");

    private final UUID autor = UUID.randomUUID();
    private final UUID professor = UUID.randomUUID();

    private Arquivo registrar(OrigemArquivo origem) {
        Arquivo arquivo = new Arquivo(
                UUID.randomUUID(), "artigo.pdf", "dados/arquivos/x", "application/pdf", 1024L, autor, origem);
        when(arquivoRepository.findById(arquivo.getId())).thenReturn(Optional.of(arquivo));
        return arquivo;
    }

    @Test
    void professorDaTurmaDoAutorBaixaAProducaoDele() {
        Arquivo producao = registrar(OrigemArquivo.PRODUCAO_ALUNO);
        when(turmaFacade.professorEnsinaAluno(professor, autor)).thenReturn(true);

        assertThat(arquivoService.podeSerBaixadoPor(producao.getId(), professor, true)).isTrue();
    }

    /** O furo que esta fatia fechou: professor sem vinculo com o autor nao baixa. */
    @Test
    void professorDeOutraTurmaNaoBaixaAProducaoDoAluno() {
        Arquivo producao = registrar(OrigemArquivo.PRODUCAO_ALUNO);
        when(turmaFacade.professorEnsinaAluno(professor, autor)).thenReturn(false);

        assertThat(arquivoService.podeSerBaixadoPor(producao.getId(), professor, true)).isFalse();
    }

    @Test
    void oProprioAutorSempreBaixaOQueEnviou() {
        Arquivo producao = registrar(OrigemArquivo.PRODUCAO_ALUNO);

        assertThat(arquivoService.podeSerBaixadoPor(producao.getId(), autor, false)).isTrue();
    }

    /**
     * Material do professor continua aberto a qualquer autenticado — e por isso nem
     * chega a perguntar a TurmaFacade.
     */
    @Test
    void anexoDeOrientacaoContinuaAbertoSemConsultarVinculo() {
        Arquivo anexo = registrar(OrigemArquivo.ANEXO_ORIENTACAO);
        UUID qualquerAluno = UUID.randomUUID();

        assertThat(arquivoService.podeSerBaixadoPor(anexo.getId(), qualquerAluno, false)).isTrue();
        verify(turmaFacade, never()).professorEnsinaAluno(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any());
    }

    @Test
    void arquivoQueNaoExisteNaoEBaixadoPorNinguem() {
        UUID inexistente = UUID.randomUUID();
        when(arquivoRepository.findById(inexistente)).thenReturn(Optional.empty());

        assertThat(arquivoService.podeSerBaixadoPor(inexistente, professor, true)).isFalse();
    }

    @Test
    void falhaAoSalvarMetadadoRemoveArquivoFisico() throws Exception {
        ArquivoService service = new ArquivoService(arquivoRepository, turmaFacade, diretorioTemporario.toString());
        MockMultipartFile enviado = new MockMultipartFile(
                "arquivo", "guia.pdf", "application/pdf", new byte[] {1, 2, 3});
        when(arquivoRepository.save(any(Arquivo.class))).thenThrow(new IllegalStateException("falha"));

        org.assertj.core.api.Assertions.assertThatThrownBy(() -> service.armazenar(
                        enviado, professor, OrigemArquivo.MATERIAL_BIBLIOTECA))
                .isInstanceOf(IllegalStateException.class);

        try (java.util.stream.Stream<Path> arquivos = Files.list(diretorioTemporario)) {
            assertThat(arquivos.toList()).isEmpty();
        }
    }

    @Test
    void removerSoApagaArquivoFisicoDepoisDoCommit() throws Exception {
        Path caminho = Files.createFile(diretorioTemporario.resolve("material.pdf"));
        Arquivo material = new Arquivo(UUID.randomUUID(), "material.pdf", caminho.toString(),
                "application/pdf", 1L, professor, OrigemArquivo.MATERIAL_BIBLIOTECA);
        when(arquivoRepository.findById(material.getId())).thenReturn(Optional.of(material));
        ArquivoService service = new ArquivoService(arquivoRepository, turmaFacade, diretorioTemporario.toString());

        TransactionSynchronizationManager.initSynchronization();
        try {
            service.remover(material.getId());
            assertThat(Files.exists(caminho)).isTrue();
            for (TransactionSynchronization sincronizacao : TransactionSynchronizationManager.getSynchronizations()) {
                sincronizacao.afterCommit();
            }
            assertThat(Files.exists(caminho)).isFalse();
        } finally {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }

    @Test
    void rollbackDaRemocaoPreservaArquivoFisico() throws Exception {
        Path caminho = Files.createFile(diretorioTemporario.resolve("material.pdf"));
        Arquivo material = new Arquivo(UUID.randomUUID(), "material.pdf", caminho.toString(),
                "application/pdf", 1L, professor, OrigemArquivo.MATERIAL_BIBLIOTECA);
        when(arquivoRepository.findById(material.getId())).thenReturn(Optional.of(material));
        ArquivoService service = new ArquivoService(arquivoRepository, turmaFacade, diretorioTemporario.toString());

        TransactionSynchronizationManager.initSynchronization();
        try {
            service.remover(material.getId());
            for (TransactionSynchronization sincronizacao : TransactionSynchronizationManager.getSynchronizations()) {
                sincronizacao.afterCompletion(TransactionSynchronization.STATUS_ROLLED_BACK);
            }
            assertThat(Files.exists(caminho)).isTrue();
        } finally {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }

    @Test
    void rollbackDoArmazenamentoLimpaArquivoNovo() throws Exception {
        ArquivoService service = new ArquivoService(arquivoRepository, turmaFacade, diretorioTemporario.toString());
        MockMultipartFile enviado = new MockMultipartFile(
                "arquivo", "novo.pdf", "application/pdf", new byte[] {1, 2, 3});

        TransactionSynchronizationManager.initSynchronization();
        try {
            service.armazenar(enviado, professor, OrigemArquivo.MATERIAL_BIBLIOTECA);
            try (java.util.stream.Stream<Path> arquivos = Files.list(diretorioTemporario)) {
                assertThat(arquivos.count()).isEqualTo(1);
            }
            for (TransactionSynchronization sincronizacao : TransactionSynchronizationManager.getSynchronizations()) {
                sincronizacao.afterCompletion(TransactionSynchronization.STATUS_ROLLED_BACK);
            }
            try (java.util.stream.Stream<Path> arquivos = Files.list(diretorioTemporario)) {
                assertThat(arquivos.toList()).isEmpty();
            }
        } finally {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }

    // --- foto de perfil (JC0064) -----------------------------------------------

    private static final byte[] PNG = {(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, 1, 2, 3};

    private ArquivoService servicoNoDiretorioTemporario() {
        return new ArquivoService(arquivoRepository, turmaFacade, diretorioTemporario.toString());
    }

    @Test
    void guardaFotoPngComOrigemDeFotoDePerfil() {
        MockMultipartFile foto = new MockMultipartFile("foto", "eu.png", "image/png", PNG);

        servicoNoDiretorioTemporario().armazenarFotoDePerfil(foto, autor);

        ArgumentCaptor<Arquivo> gravado = ArgumentCaptor.forClass(Arquivo.class);
        verify(arquivoRepository).save(gravado.capture());
        assertThat(gravado.getValue().getOrigem()).isEqualTo(OrigemArquivo.FOTO_PERFIL);
        assertThat(gravado.getValue().getEnviadoPor()).isEqualTo(autor);
    }

    /** Content-Type de imagem nao basta: os bytes precisam ser de PNG ou JPEG. */
    @Test
    void recusaTextoDisfarcadoDeFotoSemGravar() {
        MockMultipartFile falsa = new MockMultipartFile("foto", "eu.png", "image/png", "<script>".getBytes());

        assertThatThrownBy(() -> servicoNoDiretorioTemporario().armazenarFotoDePerfil(falsa, autor))
                .isInstanceOf(ArquivoInvalidoException.class)
                .hasMessageContaining("PNG ou JPEG");
        verify(arquivoRepository, never()).save(any());
    }

    @Test
    void recusaFotoAcimaDe2Mb() {
        byte[] grande = new byte[(int) ArquivoService.TAMANHO_MAXIMO_DA_FOTO + 1];
        System.arraycopy(PNG, 0, grande, 0, PNG.length);
        MockMultipartFile foto = new MockMultipartFile("foto", "grande.png", "image/png", grande);

        assertThatThrownBy(() -> servicoNoDiretorioTemporario().armazenarFotoDePerfil(foto, autor))
                .isInstanceOf(ArquivoInvalidoException.class)
                .hasMessageContaining("2 MB");
        verify(arquivoRepository, never()).save(any());
    }

    // --- caminho relativo (JC0051) ---------------------------------------------

    @Test
    void aFichaGuardaSoONomeDoArquivoENaoOCaminhoAbsoluto() {
        MockMultipartFile anexo = new MockMultipartFile("arquivo", "guia.pdf", "application/pdf", new byte[] {1, 2});

        servicoNoDiretorioTemporario().armazenar(anexo, autor, OrigemArquivo.ANEXO_ORIENTACAO);

        ArgumentCaptor<Arquivo> gravado = ArgumentCaptor.forClass(Arquivo.class);
        verify(arquivoRepository).save(gravado.capture());
        String caminho = gravado.getValue().getCaminhoArmazenamento();
        assertThat(caminho).isEqualTo(gravado.getValue().getId().toString());
        assertThat(caminho).doesNotContain("/").doesNotContain("\\");
        assertThat(diretorioTemporario.resolve(caminho)).exists();
    }

    /** Ler monta o caminho com a pasta configurada: e o que deixa o backup portavel. */
    @Test
    void lerUsaAPastaConfiguradaMaisONomeDaFicha() throws Exception {
        Path conteudo = diretorioTemporario.resolve("ficha-relativa");
        Files.write(conteudo, new byte[] {7, 8, 9});
        Arquivo arquivo = new Arquivo(
                UUID.randomUUID(), "x.pdf", "ficha-relativa", "application/pdf", 3L, autor, OrigemArquivo.ANEXO_ORIENTACAO);
        when(arquivoRepository.findById(arquivo.getId())).thenReturn(Optional.of(arquivo));

        try (java.io.InputStream entrada = servicoNoDiretorioTemporario().abrirConteudo(arquivo.getId())) {
            assertThat(entrada.readAllBytes()).containsExactly(7, 8, 9);
        }
    }

    @Test
    void removerApagaOArquivoNaPastaConfigurada() throws Exception {
        Path conteudo = diretorioTemporario.resolve("para-apagar");
        Files.write(conteudo, new byte[] {1});
        Arquivo arquivo = new Arquivo(
                UUID.randomUUID(), "x.pdf", "para-apagar", "application/pdf", 1L, autor, OrigemArquivo.ANEXO_ORIENTACAO);
        when(arquivoRepository.findById(arquivo.getId())).thenReturn(Optional.of(arquivo));

        servicoNoDiretorioTemporario().remover(arquivo.getId());

        assertThat(conteudo).doesNotExist();
    }
}

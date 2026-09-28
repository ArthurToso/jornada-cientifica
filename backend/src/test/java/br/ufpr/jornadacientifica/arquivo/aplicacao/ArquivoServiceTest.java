package br.ufpr.jornadacientifica.arquivo.aplicacao;

import br.ufpr.jornadacientifica.arquivo.dominio.Arquivo;
import br.ufpr.jornadacientifica.arquivo.dominio.OrigemArquivo;
import br.ufpr.jornadacientifica.arquivo.infra.ArquivoRepository;
import br.ufpr.jornadacientifica.turma.TurmaFacade;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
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
}

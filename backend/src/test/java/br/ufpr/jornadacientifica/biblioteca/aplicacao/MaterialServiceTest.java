package br.ufpr.jornadacientifica.biblioteca.aplicacao;

import br.ufpr.jornadacientifica.arquivo.ArquivoFacade;
import br.ufpr.jornadacientifica.arquivo.api.ArquivoDTO;
import br.ufpr.jornadacientifica.biblioteca.api.MaterialDTO;
import br.ufpr.jornadacientifica.biblioteca.api.OpcoesBibliotecaDTO;
import br.ufpr.jornadacientifica.biblioteca.dominio.Material;
import br.ufpr.jornadacientifica.biblioteca.infra.MaterialRepository;
import br.ufpr.jornadacientifica.jornada.JornadaFacade;
import br.ufpr.jornadacientifica.jornada.api.FaseResumoDTO;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MaterialServiceTest {

    private final MaterialRepository repository = mock(MaterialRepository.class);
    private final ArquivoFacade arquivoFacade = mock(ArquivoFacade.class);
    private final JornadaFacade jornadaFacade = mock(JornadaFacade.class);
    private final MaterialService service = new MaterialService(repository, arquivoFacade, jornadaFacade);

    private final UUID professorId = UUID.randomUUID();
    private final UUID faseId = UUID.randomUUID();
    private final UUID arquivoId = UUID.randomUUID();
    private final MockMultipartFile arquivo =
            new MockMultipartFile("arquivo", "guia.pdf", "application/pdf", new byte[] {1, 2});

    @Test
    void publicaMaterialEAssociaFase() {
        when(jornadaFacade.existeFase(faseId)).thenReturn(true);
        ArquivoDTO arquivoDTO = new ArquivoDTO(arquivoId, "guia.pdf", "application/pdf", 2L, professorId);
        when(arquivoFacade.armazenarMaterialDaBiblioteca(arquivo, professorId)).thenReturn(arquivoDTO);
        when(arquivoFacade.obterMetadado(arquivoId)).thenReturn(Optional.of(arquivoDTO));

        MaterialDTO resultado = service.publicar(
                professorId, arquivo, "Guia", "Leitura", faseId, "Metodologia");

        assertThat(resultado.titulo()).isEqualTo("Guia");
        assertThat(resultado.arquivo().id()).isEqualTo(arquivoId);
        verify(repository).save(any(Material.class));
    }

    @Test
    void recusaFaseInexistenteAntesDeArmazenarArquivo() {
        when(jornadaFacade.existeFase(faseId)).thenReturn(false);

        assertThatThrownBy(() -> service.publicar(
                professorId, arquivo, "Guia", "Leitura", faseId, null))
                .isInstanceOf(MaterialInvalidoException.class);

        verify(arquivoFacade, never()).armazenarMaterialDaBiblioteca(any(), any());
        verify(repository, never()).save(any(Material.class));
    }

    @Test
    void recusaMetadadosInvalidosComoRequisicaoInvalida() {
        assertThatThrownBy(() -> service.publicar(
                professorId, arquivo, " ", "Leitura", null, null))
                .isInstanceOf(MaterialInvalidoException.class);

        verify(arquivoFacade, never()).armazenarMaterialDaBiblioteca(any(), any());
    }

    @Test
    void removeArquivoQuandoPersistenciaDoMaterialFalha() {
        when(jornadaFacade.existeFase(faseId)).thenReturn(true);
        ArquivoDTO arquivoDTO = new ArquivoDTO(arquivoId, "guia.pdf", "application/pdf", 2L, professorId);
        when(arquivoFacade.armazenarMaterialDaBiblioteca(arquivo, professorId)).thenReturn(arquivoDTO);
        when(repository.save(any(Material.class))).thenThrow(new IllegalStateException("falha"));

        assertThatThrownBy(() -> service.publicar(
                professorId, arquivo, "Guia", "Leitura", faseId, null))
                .isInstanceOf(IllegalStateException.class);

        verify(arquivoFacade).remover(arquivoId);
    }

    @Test
    void listaFasesECategoriasParaOsFiltros() {
        FaseResumoDTO fase = new FaseResumoDTO(faseId, 1, "Aprendiz de Titulo");
        when(jornadaFacade.listarResumosDasFases()).thenReturn(List.of(fase));
        when(repository.findDistinctCategoriaByCategoriaIsNotNullOrderByCategoriaAsc())
                .thenReturn(List.of("Metodologia"));

        OpcoesBibliotecaDTO resultado = service.listarOpcoes();

        assertThat(resultado.fases()).containsExactly(fase);
        assertThat(resultado.categorias()).containsExactly("Metodologia");
    }
}

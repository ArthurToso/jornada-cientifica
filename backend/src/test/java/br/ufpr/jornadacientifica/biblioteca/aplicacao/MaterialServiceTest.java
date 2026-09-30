package br.ufpr.jornadacientifica.biblioteca.aplicacao;

import br.ufpr.jornadacientifica.arquivo.ArquivoFacade;
import br.ufpr.jornadacientifica.arquivo.api.ArquivoDTO;
import br.ufpr.jornadacientifica.biblioteca.api.MaterialDTO;
import br.ufpr.jornadacientifica.biblioteca.api.OpcoesBibliotecaDTO;
import br.ufpr.jornadacientifica.biblioteca.api.AtualizacaoMaterialRequest;
import br.ufpr.jornadacientifica.biblioteca.api.EstatisticasBibliotecaDTO;
import br.ufpr.jornadacientifica.biblioteca.dominio.Material;
import br.ufpr.jornadacientifica.biblioteca.infra.MaterialRepository;
import br.ufpr.jornadacientifica.comum.excecao.RecursoNaoEncontradoException;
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
        when(repository.listarCategorias())
                .thenReturn(List.of("Metodologia"));

        OpcoesBibliotecaDTO resultado = service.listarOpcoes();

        assertThat(resultado.fases()).containsExactly(fase);
        assertThat(resultado.categorias()).containsExactly("Metodologia");
    }

    @Test
    void atualizaMetadadosDoProprioProfessor() {
        Material material = new Material(arquivoId, professorId, faseId, "Antigo", "Descricao", "Antiga");
        when(repository.findById(material.getId())).thenReturn(Optional.of(material));
        when(jornadaFacade.existeFase(faseId)).thenReturn(true);
        when(arquivoFacade.obterMetadado(arquivoId))
                .thenReturn(Optional.of(new ArquivoDTO(arquivoId, "guia.pdf", "application/pdf", 2, professorId)));

        MaterialDTO resultado = service.atualizarMetadados(
                professorId, material.getId(), new AtualizacaoMaterialRequest("Novo", "Texto", faseId, "Nova"));

        assertThat(resultado.titulo()).isEqualTo("Novo");
        assertThat(resultado.categoria()).isEqualTo("Nova");
    }

    @Test
    void ocultaMaterialSemExcluirArquivo() {
        Material material = new Material(arquivoId, professorId, faseId, "Guia", "Descricao", null);
        when(repository.findById(material.getId())).thenReturn(Optional.of(material));
        when(arquivoFacade.obterMetadado(arquivoId))
                .thenReturn(Optional.of(new ArquivoDTO(arquivoId, "guia.pdf", "application/pdf", 2, professorId)));

        MaterialDTO resultado = service.alterarVisibilidade(professorId, material.getId(), false);

        assertThat(resultado.visivel()).isFalse();
        verify(arquivoFacade, never()).remover(any());
    }

    @Test
    void substituiArquivoERemoveAnterior() {
        Material material = new Material(arquivoId, professorId, faseId, "Guia", "Descricao", null);
        UUID novoArquivoId = UUID.randomUUID();
        ArquivoDTO anterior = new ArquivoDTO(arquivoId, "antigo.pdf", "application/pdf", 2, professorId);
        ArquivoDTO novo = new ArquivoDTO(novoArquivoId, "novo.pdf", "application/pdf", 3, professorId);
        when(repository.findById(material.getId())).thenReturn(Optional.of(material));
        when(arquivoFacade.obterMetadado(arquivoId)).thenReturn(Optional.of(anterior));
        when(arquivoFacade.armazenarMaterialDaBiblioteca(arquivo, professorId)).thenReturn(novo);

        service.substituirArquivo(professorId, material.getId(), arquivo);

        assertThat(material.getArquivoId()).isEqualTo(novoArquivoId);
        verify(arquivoFacade).remover(arquivoId);
    }

    @Test
    void removeMaterialDoProprioProfessor() {
        Material material = new Material(arquivoId, professorId, faseId, "Guia", "Descricao", null);
        when(repository.findById(material.getId())).thenReturn(Optional.of(material));

        service.remover(professorId, material.getId());

        verify(repository).delete(material);
        verify(arquivoFacade).remover(arquivoId);
    }

    @Test
    void buscaApenasMateriaisVisiveisComFiltros() {
        Material material = new Material(arquivoId, professorId, faseId, "Guia de metodos", "Leitura", "Metodologia");
        when(repository.buscarVisiveis("guia", faseId, "Metodologia")).thenReturn(List.of(material));
        ArquivoDTO arquivoDTO = new ArquivoDTO(arquivoId, "guia.pdf", "application/pdf", 2L, professorId);
        when(arquivoFacade.obterMetadado(arquivoId)).thenReturn(Optional.of(arquivoDTO));

        List<MaterialDTO> resultado = service.buscar(" guia ", faseId, " Metodologia ");

        assertThat(resultado).extracting(MaterialDTO::titulo).containsExactly("Guia de metodos");
        verify(repository).buscarVisiveis("guia", faseId, "Metodologia");
    }

    @Test
    void listaMaterialOcultoDoProprioProfessorParaAdministracao() {
        Material oculto = new Material(arquivoId, professorId, faseId, "Guia", "Leitura", null);
        oculto.alterarVisibilidade(false);
        when(repository.findAllByProfessorIdOrderByPublicadoEmDesc(professorId)).thenReturn(List.of(oculto));
        when(arquivoFacade.obterMetadado(arquivoId)).thenReturn(Optional.of(
                new ArquivoDTO(arquivoId, "guia.pdf", "application/pdf", 2L, professorId)));

        assertThat(service.listarDoProfessor(professorId)).singleElement()
                .satisfies(material -> assertThat(material.visivel()).isFalse());
    }

    @Test
    void alunoNaoBaixaMaterialOculto() {
        Material material = new Material(arquivoId, professorId, faseId, "Guia", "Leitura", null);
        material.alterarVisibilidade(false);
        when(repository.findById(material.getId())).thenReturn(Optional.of(material));

        assertThatThrownBy(() -> service.obterParaDownload(material.getId(), UUID.randomUUID(), false))
                .isInstanceOf(RecursoNaoEncontradoException.class);
    }

    @Test
    void recomendaMateriaisDaFaseAtual() {
        when(jornadaFacade.obterFaseAtualDoAluno(professorId)).thenReturn(java.util.Optional.of(faseId));
        Material material = new Material(arquivoId, professorId, faseId, "Guia", "Leitura", null);
        when(repository.buscarRecomendados(faseId)).thenReturn(List.of(material));
        when(arquivoFacade.obterMetadado(arquivoId))
                .thenReturn(Optional.of(new ArquivoDTO(arquivoId, "guia.pdf", "application/pdf", 2, professorId)));

        List<MaterialDTO> resultado = service.recomendarPara(professorId);

        assertThat(resultado).extracting(MaterialDTO::titulo).containsExactly("Guia");
    }

    @Test
    void permiteReproducaoDeVideoVisivel() {
        Material material = new Material(arquivoId, professorId, faseId, "Aula", "Video", null);
        when(repository.findById(material.getId())).thenReturn(Optional.of(material));
        when(arquivoFacade.obterMetadado(arquivoId)).thenReturn(Optional.of(
                new ArquivoDTO(arquivoId, "aula.mp4", "video/mp4", 2, professorId)));

        MaterialDTO resultado = service.obterParaReproducao(material.getId(), UUID.randomUUID(), false);

        assertThat(resultado.arquivo().tipoConteudo()).isEqualTo("video/mp4");
    }

    @Test
    void recusaFormatoQueNaoEVideo() {
        Material material = new Material(arquivoId, professorId, faseId, "Guia", "PDF", null);
        when(repository.findById(material.getId())).thenReturn(Optional.of(material));
        when(arquivoFacade.obterMetadado(arquivoId)).thenReturn(Optional.of(
                new ArquivoDTO(arquivoId, "guia.pdf", "application/pdf", 2, professorId)));

        assertThatThrownBy(() -> service.obterParaReproducao(material.getId(), UUID.randomUUID(), false))
                .isInstanceOf(MaterialInvalidoException.class);
    }

    @Test
    void calculaEstatisticasDoProfessor() {
        Material material = new Material(arquivoId, professorId, faseId, "Guia", "Leitura", null);
        material.registrarVisualizacao();
        material.registrarDownload();
        when(repository.findAllByProfessorIdOrderByPublicadoEmDesc(professorId)).thenReturn(List.of(material));

        EstatisticasBibliotecaDTO resultado = service.estatisticas(professorId);

        assertThat(resultado.totalMateriais()).isEqualTo(1);
        assertThat(resultado.totalVisualizacoes()).isEqualTo(1);
        assertThat(resultado.totalDownloads()).isEqualTo(1);
        assertThat(resultado.materialMaisAcessado().titulo()).isEqualTo("Guia");
    }
}

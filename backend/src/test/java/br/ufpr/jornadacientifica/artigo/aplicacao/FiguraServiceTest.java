package br.ufpr.jornadacientifica.artigo.aplicacao;

import br.ufpr.jornadacientifica.arquivo.ArquivoFacade;
import br.ufpr.jornadacientifica.arquivo.api.ArquivoDTO;
import br.ufpr.jornadacientifica.artigo.api.FiguraDTO;
import br.ufpr.jornadacientifica.artigo.dominio.Figura;
import br.ufpr.jornadacientifica.artigo.infra.FiguraRepository;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class FiguraServiceTest {
    @Test
    void gravaFiguraComLegendaEOrdem() {
        UUID alunoId = UUID.randomUUID();
        UUID etapaId = UUID.randomUUID();
        UUID arquivoId = UUID.randomUUID();
        FiguraRepository repository = mock(FiguraRepository.class);
        ArquivoFacade arquivoFacade = mock(ArquivoFacade.class);
        when(repository.findByAlunoIdAndEtapaIdOrderByOrdemAsc(alunoId, etapaId)).thenReturn(List.of());
        when(arquivoFacade.armazenarImagemDaProducao(any(), any())).thenReturn(
                new ArquivoDTO(arquivoId, "figura.png", "image/png", 4, alunoId));
        when(repository.save(any())).thenAnswer(invocacao -> invocacao.getArgument(0));

        FiguraService service = new FiguraService(repository, arquivoFacade);
        FiguraDTO figura = service.cadastrar(alunoId, etapaId,
                new MockMultipartFile("arquivo", "figura.png", "image/png", new byte[] {1, 2}),
                "Distribuição dos resultados", "Elaborado pelo autor");

        assertThat(figura.ordem()).isEqualTo(1);
        assertThat(figura.legenda()).isEqualTo("Distribuição dos resultados");
    }
}

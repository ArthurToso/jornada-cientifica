package br.ufpr.jornadacientifica.jornada.infra;

import br.ufpr.jornadacientifica.arquivo.ArquivoFacade;
import br.ufpr.jornadacientifica.arquivo.api.ArquivoDTO;
import br.ufpr.jornadacientifica.identidade.IdentidadeFacade;
import br.ufpr.jornadacientifica.identidade.api.UsuarioDTO;
import br.ufpr.jornadacientifica.jornada.aplicacao.OrientacaoService;
import br.ufpr.jornadacientifica.jornada.dominio.Fase;
import br.ufpr.jornadacientifica.jornada.dominio.Orientacao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.boot.DefaultApplicationArguments;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Orientacao padrao da Fase 1 na demonstracao: nasce com o texto do professor
 * orientador e nao sobrescreve o texto que ja esta no banco a cada reinicio.
 */
class SeedDemoOrientacaoTest {

    private final OrientacaoService orientacaoService = mock(OrientacaoService.class);
    private final OrientacaoRepository orientacaoRepository = mock(OrientacaoRepository.class);
    private final FaseRepository faseRepository = mock(FaseRepository.class);
    private final ArquivoFacade arquivoFacade = mock(ArquivoFacade.class);
    private final IdentidadeFacade identidadeFacade = mock(IdentidadeFacade.class);

    private final SeedDemoOrientacao seed = new SeedDemoOrientacao(
            orientacaoService, orientacaoRepository, faseRepository, arquivoFacade, identidadeFacade);

    private final Fase fase1 = new Fase(1, "Aprendiz de Título", "Descrição.", 60, 100);

    @BeforeEach
    void prepararFaseEProfessora() {
        when(faseRepository.findByOrdem(1)).thenReturn(Optional.of(fase1));
        UsuarioDTO professora = new UsuarioDTO(UUID.randomUUID(), "Prof um", "profa@ufpr.br", "PROFESSOR");
        when(identidadeFacade.obterUsuarioPorEmail("profa@ufpr.br")).thenReturn(Optional.of(professora));
        // Anexos ja presentes: estes testes olham so o texto.
        ArquivoDTO anexo = new ArquivoDTO(UUID.randomUUID(), "a.pdf", "application/pdf", 10, professora.id());
        when(orientacaoService.listarAnexos(fase1.getId())).thenReturn(List.of(anexo));
    }

    @Test
    void devePublicarOTextoDoProfessorQuandoAFaseNaoTemOrientacao() throws Exception {
        when(orientacaoRepository.findByFaseId(fase1.getId())).thenReturn(Optional.empty());

        seed.run(new DefaultApplicationArguments());

        ArgumentCaptor<String> texto = ArgumentCaptor.forClass(String.class);
        verify(orientacaoService).publicar(any(UUID.class), texto.capture());
        assertThat(texto.getValue())
                .startsWith("Bem-vindo à primeira fase da sua jornada.")
                .contains("Você é convidado a ser um aprendiz de título.");
    }

    @Test
    void naoDeveSobrescreverAOrientacaoQueOProfessorJaPublicou() throws Exception {
        Orientacao doProfessor = new Orientacao(fase1.getId(), "Texto editado pela tela.");
        when(orientacaoRepository.findByFaseId(fase1.getId())).thenReturn(Optional.of(doProfessor));

        seed.run(new DefaultApplicationArguments());

        verify(orientacaoService, never()).publicar(any(UUID.class), anyString());
    }
}

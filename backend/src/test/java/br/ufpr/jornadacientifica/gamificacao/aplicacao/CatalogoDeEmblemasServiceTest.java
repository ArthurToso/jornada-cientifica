package br.ufpr.jornadacientifica.gamificacao.aplicacao;

import br.ufpr.jornadacientifica.comum.excecao.RecursoNaoEncontradoException;
import br.ufpr.jornadacientifica.gamificacao.api.EmblemaDoCatalogoDTO;
import br.ufpr.jornadacientifica.gamificacao.dominio.Emblema;
import br.ufpr.jornadacientifica.gamificacao.infra.EmblemaRepository;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** RF90: o professor lista as medalhas e troca o nome de uma pela ordem da fase. */
class CatalogoDeEmblemasServiceTest {

    private final EmblemaRepository emblemaRepository = mock(EmblemaRepository.class);
    private final CatalogoDeEmblemasService service = new CatalogoDeEmblemasService(emblemaRepository);

    @Test
    void listaAsMedalhasComAOrdemDaFase() {
        Emblema primeira = new Emblema("A", "Aprendiz de Título", "d", "1", 1, 1);
        Emblema segunda = new Emblema("B", "Especialista em Introdução", "d", "2", 2, 2);
        when(emblemaRepository.findAllByOrderByOrdemExibicao()).thenReturn(List.of(primeira, segunda));

        List<EmblemaDoCatalogoDTO> medalhas = service.listar();

        assertThat(medalhas).containsExactly(
                new EmblemaDoCatalogoDTO(1, "Aprendiz de Título"),
                new EmblemaDoCatalogoDTO(2, "Especialista em Introdução"));
    }

    @Test
    void renomearTrocaONomeDaMedalhaDaFase() {
        Emblema emblema = new Emblema("A", "Aprendiz de Título", "d", "1", 1, 1);
        when(emblemaRepository.findByCriterioFaseOrdem(1)).thenReturn(Optional.of(emblema));

        EmblemaDoCatalogoDTO salvo = service.renomear(1, " Primeiro título ");

        assertThat(salvo).isEqualTo(new EmblemaDoCatalogoDTO(1, "Primeiro título"));
        assertThat(emblema.getNome()).isEqualTo("Primeiro título");
    }

    @Test
    void faseSemMedalhaDa404() {
        when(emblemaRepository.findByCriterioFaseOrdem(9)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.renomear(9, "Qualquer"))
                .isInstanceOf(RecursoNaoEncontradoException.class);
    }
}

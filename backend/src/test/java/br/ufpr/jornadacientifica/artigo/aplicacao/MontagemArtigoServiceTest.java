package br.ufpr.jornadacientifica.artigo.aplicacao;

import br.ufpr.jornadacientifica.artigo.api.ArtigoMontadoDTO;
import br.ufpr.jornadacientifica.jornada.JornadaFacade;
import br.ufpr.jornadacientifica.jornada.api.EtapaDTO;
import br.ufpr.jornadacientifica.jornada.api.JornadaDTO;
import br.ufpr.jornadacientifica.submissao.SubmissaoFacade;
import br.ufpr.jornadacientifica.submissao.api.SubmissaoDTO;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class MontagemArtigoServiceTest {

    private final JornadaFacade jornadaFacade = mock(JornadaFacade.class);
    private final SubmissaoFacade submissaoFacade = mock(SubmissaoFacade.class);
    private final MontagemArtigoService service = new MontagemArtigoService(jornadaFacade, submissaoFacade);

    @Test
    void montaTodasAsSecoesPeloValorDoMomento() {
        UUID jornadaId = UUID.randomUUID();
        when(jornadaFacade.obterJornadaPorId(jornadaId))
                .thenReturn(Optional.of(new JornadaDTO(jornadaId, UUID.randomUUID(), Instant.now())));

        for (int fase = 1; fase <= 5; fase++) {
            int quantidade = fase == 2 ? 2 : fase == 5 ? 3 : 1;
            List<EtapaDTO> etapas = new java.util.ArrayList<>();
            for (int ordem = 1; ordem <= quantidade; ordem++) {
                UUID etapaId = UUID.randomUUID();
                String nome = nome(fase, ordem);
                etapas.add(new EtapaDTO(etapaId, UUID.randomUUID(), nome, "TEXTO_RICO", 1, 10000, 1));
                when(submissaoFacade.obterValorDoMomento(jornadaId, etapaId))
                        .thenReturn(Optional.of(new SubmissaoDTO(
                                UUID.randomUUID(), jornadaId, etapaId, 2, "TEXTO_RICO",
                                "conteudo " + nome, nome.length(), List.of(), Instant.now(), UUID.randomUUID())));
            }
            when(jornadaFacade.listarEtapasDaFase(fase)).thenReturn(etapas);
        }

        ArtigoMontadoDTO artigo = service.montar(jornadaId);

        assertThat(artigo.secoes()).hasSize(8);
        assertThat(artigo.secoes()).extracting("chave")
                .containsExactly("titulo", "introducao", "fundamentacao", "metodologia", "resultados", "resumo", "conclusao", "palavras-chave");
    }

    @Test
    void impedeMontagemQuandoSecaoObrigatoriaNaoFoiSubmetida() {
        UUID jornadaId = UUID.randomUUID();
        when(jornadaFacade.obterJornadaPorId(jornadaId))
                .thenReturn(Optional.of(new JornadaDTO(jornadaId, UUID.randomUUID(), Instant.now())));
        when(jornadaFacade.listarEtapasDaFase(1)).thenReturn(List.of(etapa("Título do Artigo")));
        when(submissaoFacade.obterValorDoMomento(jornadaId, UUID.fromString(
                "00000000-0000-0000-0000-000000000001"))).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.montar(jornadaId))
                .isInstanceOf(SecaoObrigatoriaAusenteException.class)
                .hasMessageContaining("Título do Artigo");
    }

    private EtapaDTO etapa(String nome) {
        return new EtapaDTO(UUID.fromString("00000000-0000-0000-0000-000000000001"), UUID.randomUUID(), nome, "TEXTO_RICO", 1, 100, 1);
    }

    private String nome(int fase, int ordem) {
        if (fase == 1) return "Título do Artigo";
        if (fase == 2 && ordem == 2) return "Introdução";
        if (fase == 2) return "Fundamentação Teórica";
        if (fase == 3) return "Metodologia";
        if (fase == 4) return "Resultados";
        if (ordem == 1) return "Resumo";
        if (ordem == 2) return "Conclusão";
        return "Palavras-chave";
    }
}

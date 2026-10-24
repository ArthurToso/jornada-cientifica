package br.ufpr.jornadacientifica.artigo.aplicacao;

import br.ufpr.jornadacientifica.artigo.api.ArtigoMontadoDTO;
import br.ufpr.jornadacientifica.jornada.JornadaFacade;
import br.ufpr.jornadacientifica.jornada.api.EtapaDTO;
import br.ufpr.jornadacientifica.jornada.api.JornadaDTO;
import br.ufpr.jornadacientifica.submissao.SubmissaoFacade;
import br.ufpr.jornadacientifica.submissao.api.SecaoDoArtigoFinalDTO;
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

    // --- artigo final como fonte (JC0066, ADR-014) ----------------------------------

    private final UUID etapaFinalId = UUID.fromString("00000000-0000-0000-0000-0000000000ff");

    /**
     * Catalogo completo, todas as origens com valor do momento, e a etapa de edicao
     * final na fase 5. Devolve o id da etapa de origem de cada nome.
     */
    private java.util.Map<String, UUID> catalogoCompleto(UUID jornadaId) {
        when(jornadaFacade.obterJornadaPorId(jornadaId))
                .thenReturn(Optional.of(new JornadaDTO(jornadaId, UUID.randomUUID(), Instant.now())));
        java.util.Map<String, UUID> origens = new java.util.HashMap<>();
        for (int fase = 1; fase <= 5; fase++) {
            int quantidade = 1;
            if (fase == 2) {
                quantidade = 2;
            }
            if (fase == 5) {
                quantidade = 3;
            }
            List<EtapaDTO> etapas = new java.util.ArrayList<>();
            for (int ordem = 1; ordem <= quantidade; ordem++) {
                UUID etapaId = UUID.randomUUID();
                String nome = nome(fase, ordem);
                origens.put(nome, etapaId);
                etapas.add(new EtapaDTO(etapaId, UUID.randomUUID(), nome, "TEXTO_RICO", 1, 10000, 1));
                when(submissaoFacade.obterValorDoMomento(jornadaId, etapaId))
                        .thenReturn(Optional.of(submissao(jornadaId, etapaId, "TEXTO_RICO", "origem " + nome)));
            }
            if (fase == 5) {
                etapas.add(new EtapaDTO(etapaFinalId, UUID.randomUUID(), "Edição final do artigo",
                        "ARTIGO_FINAL", null, null, 80));
            }
            when(jornadaFacade.listarEtapasDaFase(fase)).thenReturn(etapas);
        }
        return origens;
    }

    private SubmissaoDTO submissao(UUID jornadaId, UUID etapaId, String formato, String conteudo) {
        return new SubmissaoDTO(UUID.randomUUID(), jornadaId, etapaId, 1, formato, conteudo,
                conteudo.length(), List.of(), Instant.now(), UUID.randomUUID());
    }

    /** Um artigo final com as 8 secoes, cada uma com o texto "final <nome>". */
    private void artigoFinalEnviado(UUID jornadaId, java.util.Map<String, UUID> origens, List<String> chavesQueFaltam) {
        String conteudo = "{\"secoes\":\"mockado\"}";
        when(submissaoFacade.obterValorDoMomento(jornadaId, etapaFinalId))
                .thenReturn(Optional.of(submissao(jornadaId, etapaFinalId, "ARTIGO_FINAL", conteudo)));
        String[][] secoes = {
                {"palavras-chave", "Palavras-chave"}, {"titulo", "Título do Artigo"}, {"introducao", "Introdução"},
                {"fundamentacao", "Fundamentação Teórica"}, {"metodologia", "Metodologia"},
                {"resultados", "Resultados"}, {"resumo", "Resumo"}, {"conclusao", "Conclusão"}};
        List<SecaoDoArtigoFinalDTO> lidas = new java.util.ArrayList<>();
        for (String[] secao : secoes) {
            if (chavesQueFaltam.contains(secao[0])) {
                continue;
            }
            lidas.add(new SecaoDoArtigoFinalDTO(secao[0], origens.get(secao[1]), "TEXTO_RICO", "final " + secao[1]));
        }
        when(submissaoFacade.lerSecoesDoArtigoFinal(conteudo)).thenReturn(lidas);
    }

    /**
     * Com artigo final enviado, a exportacao usa o texto ajustado, na ordem do artigo
     * (titulo primeiro, mesmo que o JSON venha em outra ordem), e cada secao aponta para
     * a etapa de origem, que e onde as figuras estao.
     */
    @Test
    void usaOArtigoFinalQuandoEleExiste() {
        UUID jornadaId = UUID.randomUUID();
        java.util.Map<String, UUID> origens = catalogoCompleto(jornadaId);
        artigoFinalEnviado(jornadaId, origens, List.of());

        ArtigoMontadoDTO artigo = service.montar(jornadaId);

        assertThat(artigo.secoes()).extracting("chave").containsExactly(
                "titulo", "introducao", "fundamentacao", "metodologia", "resultados", "resumo", "conclusao", "palavras-chave");
        assertThat(artigo.secoes().get(3).conteudo()).isEqualTo("final Metodologia");
        assertThat(artigo.secoes().get(3).etapaId()).isEqualTo(origens.get("Metodologia"));
        assertThat(artigo.secoes().get(3).titulo()).isEqualTo("Metodologia");
    }

    /** O preview de uma fase anterior mostra as etapas, nunca o artigo final. */
    @Test
    void previewDeFaseAnteriorIgnoraOArtigoFinal() {
        UUID jornadaId = UUID.randomUUID();
        java.util.Map<String, UUID> origens = catalogoCompleto(jornadaId);
        artigoFinalEnviado(jornadaId, origens, List.of());

        ArtigoMontadoDTO artigo = service.montarDisponivelAteFase(jornadaId, 3);

        assertThat(artigo.secoes()).extracting("conteudo")
                .containsExactly("origem Título do Artigo", "origem Introdução", "origem Fundamentação Teórica", "origem Metodologia");
    }

    /** Submissao da etapa de antes da V47 (TEXTO_RICO) nunca foi lida pela exportacao. */
    @Test
    void artigoFinalAntigoEmTextoRicoNaoSubstituiAsEtapas() {
        UUID jornadaId = UUID.randomUUID();
        catalogoCompleto(jornadaId);
        when(submissaoFacade.obterValorDoMomento(jornadaId, etapaFinalId)).thenReturn(Optional.of(
                submissao(jornadaId, etapaFinalId, "TEXTO_RICO", "{\"ops\":[{\"insert\":\"x\\n\"}]}")));

        ArtigoMontadoDTO artigo = service.montar(jornadaId);

        assertThat(artigo.secoes().get(0).conteudo()).isEqualTo("origem Título do Artigo");
    }

    @Test
    void exportacaoRecusaArtigoFinalSemUmaSecao() {
        UUID jornadaId = UUID.randomUUID();
        java.util.Map<String, UUID> origens = catalogoCompleto(jornadaId);
        artigoFinalEnviado(jornadaId, origens, List.of("conclusao"));

        assertThatThrownBy(() -> service.montar(jornadaId))
                .isInstanceOf(SecaoObrigatoriaAusenteException.class)
                .hasMessageContaining("Conclusão");
    }

    @Test
    void previewDoArtigoFinalMostraAsSecoesQueExistem() {
        UUID jornadaId = UUID.randomUUID();
        java.util.Map<String, UUID> origens = catalogoCompleto(jornadaId);
        artigoFinalEnviado(jornadaId, origens, List.of("conclusao"));

        ArtigoMontadoDTO artigo = service.montarDisponivelAteFase(jornadaId, 5);

        assertThat(artigo.secoes()).hasSize(7);
        assertThat(artigo.secoes()).extracting("chave").doesNotContain("conclusao");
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

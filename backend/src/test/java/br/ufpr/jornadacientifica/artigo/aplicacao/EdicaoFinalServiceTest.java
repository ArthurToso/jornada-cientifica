package br.ufpr.jornadacientifica.artigo.aplicacao;

import br.ufpr.jornadacientifica.artigo.api.EdicaoFinalDTO;
import br.ufpr.jornadacientifica.artigo.api.SecaoEdicaoFinalDTO;
import br.ufpr.jornadacientifica.jornada.JornadaFacade;
import br.ufpr.jornadacientifica.jornada.api.EtapaDTO;
import br.ufpr.jornadacientifica.jornada.api.JornadaDTO;
import br.ufpr.jornadacientifica.submissao.SubmissaoFacade;
import br.ufpr.jornadacientifica.submissao.api.SecaoDoArtigoFinalDTO;
import br.ufpr.jornadacientifica.submissao.api.SubmissaoDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Rascunho da edicao final (JC0066). Facades mockadas, MontagemArtigoService real: e ela
 * que diz quais secoes o artigo tem, e o teste confere que o rascunho segue a mesma lista.
 */
class EdicaoFinalServiceTest {

    private final JornadaFacade jornadaFacade = mock(JornadaFacade.class);
    private final SubmissaoFacade submissaoFacade = mock(SubmissaoFacade.class);
    private final MontagemArtigoService montagem = new MontagemArtigoService(jornadaFacade, submissaoFacade);
    private final EdicaoFinalService service = new EdicaoFinalService(jornadaFacade, submissaoFacade, montagem);

    private final UUID alunoId = UUID.randomUUID();
    private final UUID jornadaId = UUID.randomUUID();
    private final UUID etapaFinalId = UUID.randomUUID();

    /** Nome da etapa de origem -> id, para os testes acharem cada uma. */
    private final Map<String, UUID> origens = new HashMap<>();

    @BeforeEach
    void configurarCatalogoComTodasAsOrigensEnviadas() {
        when(jornadaFacade.obterOuIniciarJornada(alunoId))
                .thenReturn(new JornadaDTO(jornadaId, alunoId, Instant.now()));

        catalogar(1, "Título do Artigo");
        catalogar(2, "Introdução", "Fundamentação Teórica");
        catalogar(3, "Metodologia");
        catalogar(4, "Resultados");
        List<EtapaDTO> fase5 = catalogar(5, "Resumo", "Conclusão", "Palavras-chave");
        fase5.add(new EtapaDTO(etapaFinalId, UUID.randomUUID(), "Edição final do artigo", "ARTIGO_FINAL", null, null, 80));
        when(jornadaFacade.listarEtapasDaFase(5)).thenReturn(fase5);

        for (Map.Entry<String, UUID> origem : origens.entrySet()) {
            when(submissaoFacade.obterValorDoMomento(jornadaId, origem.getValue()))
                    .thenReturn(Optional.of(submissao(origem.getValue(), "TEXTO_RICO", "origem " + origem.getKey())));
        }
        when(submissaoFacade.obterMaisRecente(jornadaId, etapaFinalId)).thenReturn(Optional.empty());
    }

    private List<EtapaDTO> catalogar(int fase, String... nomes) {
        List<EtapaDTO> etapas = new ArrayList<>();
        for (String nome : nomes) {
            UUID id = UUID.randomUUID();
            origens.put(nome, id);
            etapas.add(new EtapaDTO(id, UUID.randomUUID(), nome, "TEXTO_RICO", 10, 5000, 60));
        }
        when(jornadaFacade.listarEtapasDaFase(fase)).thenReturn(etapas);
        return etapas;
    }

    private SubmissaoDTO submissao(UUID etapaId, String formato, String conteudo) {
        return new SubmissaoDTO(UUID.randomUUID(), jornadaId, etapaId, 1, formato, conteudo,
                conteudo.length(), List.of(), Instant.now(), alunoId);
    }

    @Test
    void primeiraAberturaTrazAsOitoSecoesComOValorDoMomentoDaOrigem() {
        EdicaoFinalDTO rascunho = service.montarRascunho(alunoId);

        assertThat(rascunho.etapaId()).isEqualTo(etapaFinalId);
        assertThat(rascunho.ultimaVersao()).isNull();
        assertThat(rascunho.secoes()).extracting(SecaoEdicaoFinalDTO::chave).containsExactly(
                "titulo", "introducao", "fundamentacao", "metodologia",
                "resultados", "resumo", "conclusao", "palavras-chave");
        SecaoEdicaoFinalDTO metodologia = rascunho.secoes().get(3);
        assertThat(metodologia.etapaOrigemId()).isEqualTo(origens.get("Metodologia"));
        assertThat(metodologia.conteudo()).isEqualTo("origem Metodologia");
        assertThat(metodologia.conteudoDeOrigem()).isEqualTo("origem Metodologia");
        assertThat(metodologia.tamanhoMinimo()).isEqualTo(10);
        assertThat(metodologia.tamanhoMaximo()).isEqualTo(5000);
    }

    /** Segunda versao parte da primeira; o "Reimportar" continua trazendo a origem. */
    @Test
    void versaoSeguinteParteDaUltimaEnviadaDoArtigoFinal() {
        String conteudoFinal = "{\"secoes\":[]}";
        SubmissaoDTO ultima = new SubmissaoDTO(UUID.randomUUID(), jornadaId, etapaFinalId, 3, "ARTIGO_FINAL",
                conteudoFinal, 100, List.of(), Instant.now(), alunoId);
        when(submissaoFacade.obterMaisRecente(jornadaId, etapaFinalId)).thenReturn(Optional.of(ultima));
        when(submissaoFacade.lerSecoesDoArtigoFinal(conteudoFinal)).thenReturn(List.of(
                new SecaoDoArtigoFinalDTO("metodologia", origens.get("Metodologia"), "TEXTO_RICO", "metodologia ajustada")));

        EdicaoFinalDTO rascunho = service.montarRascunho(alunoId);

        assertThat(rascunho.ultimaVersao()).isEqualTo(3);
        SecaoEdicaoFinalDTO metodologia = rascunho.secoes().get(3);
        assertThat(metodologia.conteudo()).isEqualTo("metodologia ajustada");
        assertThat(metodologia.conteudoDeOrigem()).isEqualTo("origem Metodologia");
        // Secao que nao estava no artigo final anterior volta da origem.
        assertThat(rascunho.secoes().get(4).conteudo()).isEqualTo("origem Resultados");
    }

    /** Submissao da etapa de antes da V47, em TEXTO_RICO, nao tem secoes para continuar. */
    @Test
    void ignoraVersaoAntigaDaEtapaQueNaoTemSecoes() {
        SubmissaoDTO antiga = submissao(etapaFinalId, "TEXTO_RICO", "{\"ops\":[{\"insert\":\"texto\\n\"}]}");
        when(submissaoFacade.obterMaisRecente(jornadaId, etapaFinalId)).thenReturn(Optional.of(antiga));

        EdicaoFinalDTO rascunho = service.montarRascunho(alunoId);

        assertThat(rascunho.secoes().get(0).conteudo()).isEqualTo("origem Título do Artigo");
    }

    @Test
    void origemSemNenhumaSubmissaoImpedeAMontagemDizendoQualFalta() {
        when(submissaoFacade.obterValorDoMomento(jornadaId, origens.get("Resultados"))).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.montarRascunho(alunoId))
                .isInstanceOf(SecaoObrigatoriaAusenteException.class)
                .hasMessageContaining("Resultados");
    }

    @Test
    void semEtapaDeEdicaoFinalCadastradaNaoHaRascunho() {
        when(jornadaFacade.listarEtapasDaFase(5)).thenReturn(List.of());

        assertThatThrownBy(() -> service.montarRascunho(alunoId))
                .isInstanceOf(SecaoObrigatoriaAusenteException.class)
                .hasMessageContaining("edicao final");
    }
}

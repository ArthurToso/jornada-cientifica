package br.ufpr.jornadacientifica.artigo.dominio;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DeltaParaLatexTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void converteCitacoesRepetidasParaMesmaChaveBibliografica() {
        String id = "00000000-0000-0000-0000-000000000001";
        String delta = "{\"ops\":[{\"insert\":\"A \"},{\"insert\":\"[ref]\",\"attributes\":{\"citacao\":\"" + id
                + "\"}},{\"insert\":\" e B \"},{\"insert\":\"[ref]\",\"attributes\":{\"citacao\":\"" + id + "\"}}]}";

        assertThat(DeltaParaLatex.converter(delta, objectMapper))
                .contains("A \\cite{ref00000000000000000000000000000001} e B \\cite{ref00000000000000000000000000000001}");
    }

    @Test
    void converteFormatacaoListasLinksEAcentos() {
        String delta = "{\"ops\":["
                + "{\"insert\":\"Título & \u00e1gua\",\"attributes\":{\"bold\":true}},"
                + "{\"insert\":\"\\n\"},"
                + "{\"insert\":\"Primeiro item\"},"
                + "{\"insert\":\"\\n\",\"attributes\":{\"list\":\"ordered\"}},"
                + "{\"insert\":\"site\",\"attributes\":{\"link\":\"https://example.org/a{b}\"}}"
                + "]}";

        String latex = DeltaParaLatex.converter(delta, objectMapper);

        assertThat(latex).contains("\\textbf{Título \\& água}");
        assertThat(latex).contains("\\begin{enumerate}");
        assertThat(latex).contains("\\item Primeiro item");
        assertThat(latex).contains("\\href{https://example.org/a\\{b\\}}{site}");
    }

    @Test
    void recusaComandoLaTexEmAtributoDesconhecido() {
        String delta = "{\"ops\":[{\"insert\":\"\\\\input{segredo}\",\"attributes\":{\"comando\":true}}]}";

        assertThatThrownBy(() -> DeltaParaLatex.converter(delta, objectMapper))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Formatacao nao permitida");
    }

    @Test
    void tituloEmLinhaMantemItalicoESubscrito() {
        String delta = "{\"ops\":["
                + "{\"insert\":\"Emissão de CO\"},"
                + "{\"insert\":\"2\",\"attributes\":{\"script\":\"sub\"}},"
                + "{\"insert\":\" em \"},"
                + "{\"insert\":\"Zea mays\",\"attributes\":{\"italic\":true}},"
                + "{\"insert\":\"\\n\"}"
                + "]}";

        assertThat(DeltaParaLatex.converterEmLinha(delta, objectMapper))
                .isEqualTo("Emissão de CO\\textsubscript{2} em \\textit{Zea mays}");
    }

    @Test
    void tituloEmLinhaTrocaQuebraPorEspacoEIgnoraBloco() {
        // \title{} nao aceita paragrafo: uma linha em branco ali derruba a compilacao.
        String delta = "{\"ops\":["
                + "{\"insert\":\"Primeira parte\"},"
                + "{\"insert\":\"\\n\",\"attributes\":{\"list\":\"bullet\"}},"
                + "{\"insert\":\"segunda parte\\n\"}"
                + "]}";

        String latex = DeltaParaLatex.converterEmLinha(delta, objectMapper);

        assertThat(latex).isEqualTo("Primeira parte segunda parte");
        assertThat(latex).doesNotContain("\n");
        assertThat(latex).doesNotContain("\\item");
    }

    @Test
    void escapaCaracteresDeSintaxe() {
        String delta = "{\"ops\":[{\"insert\":\"# $ % & _ { } ~ ^ \\\\\"}]}";

        assertThat(DeltaParaLatex.converter(delta, objectMapper))
                .isEqualTo("\\# \\$ \\% \\& \\_ \\{ \\} \\textasciitilde{} \\textasciicircum{} \\textbackslash{}");
    }
}

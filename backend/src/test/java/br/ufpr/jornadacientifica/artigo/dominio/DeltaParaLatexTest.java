package br.ufpr.jornadacientifica.artigo.dominio;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DeltaParaLatexTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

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
    void escapaCaracteresDeSintaxe() {
        String delta = "{\"ops\":[{\"insert\":\"# $ % & _ { } ~ ^ \\\\\"}]}";

        assertThat(DeltaParaLatex.converter(delta, objectMapper))
                .isEqualTo("\\# \\$ \\% \\& \\_ \\{ \\} \\textasciitilde{} \\textasciicircum{} \\textbackslash{}");
    }
}

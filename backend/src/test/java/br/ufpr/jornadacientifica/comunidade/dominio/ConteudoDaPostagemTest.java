package br.ufpr.jornadacientifica.comunidade.dominio;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ConteudoDaPostagemTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void aceitaDeltaComTexto() {
        String delta = "{\"ops\":[{\"insert\":\"Ola \"},{\"insert\":\"turma\",\"attributes\":{\"bold\":true}},{\"insert\":\"\\n\"}]}";

        assertThatCode(() -> ConteudoDaPostagem.validar(delta, objectMapper)).doesNotThrowAnyException();
        assertThat(ConteudoDaPostagem.extrairTextoSimples(delta, objectMapper)).isEqualTo("Ola turma\n");
    }

    /** O editor vazio do Quill manda so a quebra de linha final, nao uma string vazia. */
    @Test
    void recusaODeltaDoEditorVazio() {
        String delta = "{\"ops\":[{\"insert\":\"\\n\"}]}";

        assertThatThrownBy(() -> ConteudoDaPostagem.validar(delta, objectMapper))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("conteudo");
    }

    @Test
    void recusaJsonQueNaoEDelta() {
        assertThatThrownBy(() -> ConteudoDaPostagem.validar("{\"texto\":\"oi\"}", objectMapper))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("ops");
    }

    @Test
    void recusaTextoQueNaoEJson() {
        assertThatThrownBy(() -> ConteudoDaPostagem.validar("so texto", objectMapper))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Delta");
    }

    // --- formatos do RF62 (JC0061) ---------------------------------------------

    private String deltaCom(String atributosJson) {
        return "{\"ops\":[{\"insert\":\"trecho\",\"attributes\":" + atributosJson + "},{\"insert\":\"\\n\"}]}";
    }

    @Test
    void aceitaNegritoItalicoListaELink() {
        assertThatCode(() -> ConteudoDaPostagem.validar(deltaCom("{\"bold\":true}"), objectMapper)).doesNotThrowAnyException();
        assertThatCode(() -> ConteudoDaPostagem.validar(deltaCom("{\"italic\":true}"), objectMapper)).doesNotThrowAnyException();
        assertThatCode(() -> ConteudoDaPostagem.validar(deltaCom("{\"list\":\"ordered\"}"), objectMapper)).doesNotThrowAnyException();
        assertThatCode(() -> ConteudoDaPostagem.validar(deltaCom("{\"list\":\"bullet\"}"), objectMapper)).doesNotThrowAnyException();
        assertThatCode(() -> ConteudoDaPostagem.validar(deltaCom("{\"link\":\"https://ufpr.br\"}"), objectMapper)).doesNotThrowAnyException();
        assertThatCode(() -> ConteudoDaPostagem.validar(deltaCom("{\"link\":\"HTTP://ufpr.br\"}"), objectMapper)).doesNotThrowAnyException();
    }

    @Test
    void recusaFormatoForaDoRf62() {
        assertThatThrownBy(() -> ConteudoDaPostagem.validar(deltaCom("{\"color\":\"red\"}"), objectMapper))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("color");
        assertThatThrownBy(() -> ConteudoDaPostagem.validar(deltaCom("{\"header\":1}"), objectMapper))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> ConteudoDaPostagem.validar(deltaCom("{\"script\":\"sub\"}"), objectMapper))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void recusaTipoDeListaDesconhecido() {
        assertThatThrownBy(() -> ConteudoDaPostagem.validar(deltaCom("{\"list\":\"checked\"}"), objectMapper))
                .isInstanceOf(IllegalArgumentException.class);
    }

    /** O caso que esta validacao existe para barrar: link que vira codigo no navegador. */
    @Test
    void recusaLinkInseguro() {
        assertThatThrownBy(() -> ConteudoDaPostagem.validar(deltaCom("{\"link\":\"javascript:alert(1)\"}"), objectMapper))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("http");
        assertThatThrownBy(() -> ConteudoDaPostagem.validar(deltaCom("{\"link\":\"data:text/html,oi\"}"), objectMapper))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> ConteudoDaPostagem.validar(deltaCom("{\"link\":\"mailto:a@ufpr.br\"}"), objectMapper))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void recusaImagemEmbutida() {
        String delta = "{\"ops\":[{\"insert\":{\"image\":\"https://x/y.png\"}},{\"insert\":\"oi\\n\"}]}";

        assertThatThrownBy(() -> ConteudoDaPostagem.validar(delta, objectMapper))
                .isInstanceOf(IllegalArgumentException.class);
    }

    // --- limite de palavras do RF63 (JC0061) -----------------------------------

    private String deltaComPalavras(int quantidade) {
        return "{\"ops\":[{\"insert\":\"" + "palavra ".repeat(quantidade) + "\\n\"}]}";
    }

    @Test
    void aceitaExatamente5000Palavras() {
        assertThatCode(() -> ConteudoDaPostagem.validar(deltaComPalavras(5000), objectMapper))
                .doesNotThrowAnyException();
    }

    @Test
    void recusa5001Palavras() {
        assertThatThrownBy(() -> ConteudoDaPostagem.validar(deltaComPalavras(5001), objectMapper))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("5001")
                .hasMessageContaining("5000");
    }

    @Test
    void contaPalavrasSeparadasPorEspacosEQuebras() {
        assertThat(ConteudoDaPostagem.contarPalavras("")).isZero();
        assertThat(ConteudoDaPostagem.contarPalavras("   \n ")).isZero();
        assertThat(ConteudoDaPostagem.contarPalavras("uma")).isEqualTo(1);
        assertThat(ConteudoDaPostagem.contarPalavras("  duas   palavras \n")).isEqualTo(2);
        assertThat(ConteudoDaPostagem.contarPalavras("linha um\nlinha\tdois")).isEqualTo(4);
        assertThat(ConteudoDaPostagem.contarPalavras("artigo-cientifico")).isEqualTo(1);
    }

    /** Espaco nao separavel (U+00A0), comum em texto colado: tambem separa, como no JavaScript. */
    @Test
    void espacoNaoSeparavelTambemSepara() {
        assertThat(ConteudoDaPostagem.contarPalavras("duas\u00A0palavras")).isEqualTo(2);
        assertThat(ConteudoDaPostagem.contarPalavras("\u00A0uma")).isEqualTo(1);
        assertThat(ConteudoDaPostagem.contarPalavras("\u00A0\u00A0")).isZero();
    }

    @Test
    void conteudoSoComEspacoNaoSeparavelEVazio() {
        String delta = "{\"ops\":[{\"insert\":\"\u00A0\u00A0\\n\"}]}";

        assertThatThrownBy(() -> ConteudoDaPostagem.validar(delta, objectMapper))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("conteudo");
    }
}

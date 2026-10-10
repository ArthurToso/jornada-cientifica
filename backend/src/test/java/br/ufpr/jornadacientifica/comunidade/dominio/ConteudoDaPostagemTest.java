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
}

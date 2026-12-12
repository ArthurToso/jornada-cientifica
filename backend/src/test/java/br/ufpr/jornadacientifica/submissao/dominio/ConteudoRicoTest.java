package br.ufpr.jornadacientifica.submissao.dominio;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Teste de dominio puro, sem Spring.
 *
 * A toolbar do editor restringe a TELA; e esta validacao que restringe o DADO. Se ela
 * deixar passar um atributo que o conversor LaTeX da Fase 5 nao conhece, o problema so
 * aparece la — em cima de submissao ja entregue, que e imutavel e nao pode ser
 * corrigida no lugar. Por isso cada formato aceito e cada formato recusado tem caso
 * proprio aqui.
 */
class ConteudoRicoTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    private void validar(String delta) {
        ConteudoRico.validar(delta, objectMapper);
    }

    private String textoDe(String delta) {
        return ConteudoRico.extrairTextoSimples(delta, objectMapper);
    }

    // --- o que a toolbar oferece deve passar ---------------------------------

    @Test
    void deveAceitarTextoSemFormatacao() {
        assertThatCode(() -> validar("{\"ops\":[{\"insert\":\"Um titulo qualquer\\n\"}]}"))
                .doesNotThrowAnyException();
    }

    @Test
    void deveAceitarTodaAFormatacaoDaToolbar() {
        String delta = "{\"ops\":["
                + "{\"insert\":\"negrito\",\"attributes\":{\"bold\":true}},"
                + "{\"insert\":\"italico\",\"attributes\":{\"italic\":true}},"
                + "{\"insert\":\"2\",\"attributes\":{\"script\":\"super\"}},"
                + "{\"insert\":\"n\",\"attributes\":{\"script\":\"sub\"}},"
                + "{\"insert\":\"ufpr\",\"attributes\":{\"link\":\"https://ufpr.br\"}},"
                + "{\"insert\":\"\\n\",\"attributes\":{\"list\":\"bullet\"}},"
                + "{\"insert\":\"\\n\",\"attributes\":{\"list\":\"ordered\"}},"
                + "{\"insert\":\"\\n\",\"attributes\":{\"blockquote\":true}}"
                + "]}";

        assertThatCode(() -> validar(delta)).doesNotThrowAnyException();
    }

    // --- o que ficou de fora deve ser recusado -------------------------------

    @Test
    void deveRecusarCorDeFonte() {
        assertThatThrownBy(() ->
                validar("{\"ops\":[{\"insert\":\"oi\",\"attributes\":{\"color\":\"#ff0000\"}}]}"))
                .isInstanceOf(ConteudoRicoInvalidoException.class)
                .hasMessageContaining("color");
    }

    @Test
    void deveRecusarTamanhoDeFonteEAlinhamentoETitulo() {
        assertThatThrownBy(() ->
                validar("{\"ops\":[{\"insert\":\"oi\",\"attributes\":{\"size\":\"huge\"}}]}"))
                .isInstanceOf(ConteudoRicoInvalidoException.class);
        assertThatThrownBy(() ->
                validar("{\"ops\":[{\"insert\":\"\\n\",\"attributes\":{\"align\":\"center\"}}]}"))
                .isInstanceOf(ConteudoRicoInvalidoException.class);
        assertThatThrownBy(() ->
                validar("{\"ops\":[{\"insert\":\"\\n\",\"attributes\":{\"header\":1}}]}"))
                .isInstanceOf(ConteudoRicoInvalidoException.class);
    }

    /** Embed (imagem, formula) nao tem traducao conhecida para LaTeX na Fase 5. */
    @Test
    void deveRecusarImagemEQualquerOutroEmbed() {
        assertThatThrownBy(() ->
                validar("{\"ops\":[{\"insert\":{\"image\":\"data:image/png;base64,AAAA\"}}]}"))
                .isInstanceOf(ConteudoRicoInvalidoException.class);
    }

    /** Formato que o Quill grava para o FiguraBlot: { "figura": { "figuraId": ... } }. */
    @Test
    void aceitaFiguraNoFormatoGravadoPeloEditor() {
        validar("{\"ops\":[{\"insert\":\"Texto\\n\"},"
                + "{\"insert\":{\"figura\":{\"figuraId\":\"00000000-0000-0000-0000-000000000001\"}}},"
                + "{\"insert\":\"\\n\"}]}");
    }

    /** Era o formato que esta validacao esperava, e nenhum editor grava assim. */
    @Test
    void recusaFiguraComIdentificadorSoltoNoInsert() {
        assertThatThrownBy(() ->
                validar("{\"ops\":[{\"insert\":{\"figuraId\":\"00000000-0000-0000-0000-000000000001\"}}]}"))
                .isInstanceOf(ConteudoRicoInvalidoException.class);
    }

    @Test
    void recusaFiguraSemIdentificadorOuComIdentificadorInvalido() {
        assertThatThrownBy(() -> validar("{\"ops\":[{\"insert\":{\"figura\":{}}}]}"))
                .isInstanceOf(ConteudoRicoInvalidoException.class);
        assertThatThrownBy(() -> validar("{\"ops\":[{\"insert\":{\"figura\":{\"figuraId\":\"invalido\"}}}]}"))
                .isInstanceOf(ConteudoRicoInvalidoException.class);
    }

    @Test
    void aceitaCitacaoComIdentificadorEstavelERecusaIdentificadorInvalido() {
        validar("{\"ops\":[{\"insert\":\"[ref]\",\"attributes\":{\"citacao\":\"00000000-0000-0000-0000-000000000001\"}}]}");
        assertThatThrownBy(() -> validar("{\"ops\":[{\"insert\":\"[ref]\",\"attributes\":{\"citacao\":\"invalido\"}}]}"))
                .isInstanceOf(ConteudoRicoInvalidoException.class);
        assertThatThrownBy(() -> validar("{\"ops\":[{\"insert\":\"[ref]\",\"attributes\":{\"citacao\":\"0-0-0-0-1\"}}]}"))
                .isInstanceOf(ConteudoRicoInvalidoException.class);
        assertThatThrownBy(() -> validar("{\"ops\":[{\"insert\":\"texto importante\",\"attributes\":{\"citacao\":\"00000000-0000-0000-0000-000000000001\"}}]}"))
                .isInstanceOf(ConteudoRicoInvalidoException.class);
    }

    @Test
    void extraiUmaVezCadaReferenciaMesmoQuandoRepetida() {
        String delta = "{\"ops\":[{\"insert\":\"[ref]\",\"attributes\":{\"citacao\":\"00000000-0000-0000-0000-000000000001\"}},"
                + "{\"insert\":\"[ref]\",\"attributes\":{\"citacao\":\"00000000-0000-0000-0000-000000000001\"}}]}";
        assertThat(ConteudoRico.extrairReferencias(delta, objectMapper))
                .containsExactly(UUID.fromString("00000000-0000-0000-0000-000000000001"));
    }

    /**
     * Sem esta recusa, o link viraria XSS assim que o Quill em modo leitura
     * desenhasse o conteudo na tela do professor.
     */
    @Test
    void deveRecusarLinkComEsquemaJavascript() {
        assertThatThrownBy(() -> validar(
                "{\"ops\":[{\"insert\":\"clique\",\"attributes\":{\"link\":\"javascript:alert(1)\"}}]}"))
                .isInstanceOf(ConteudoRicoInvalidoException.class);
    }

    @Test
    void deveRecusarValorInvalidoDeListaEDeScript() {
        assertThatThrownBy(() ->
                validar("{\"ops\":[{\"insert\":\"\\n\",\"attributes\":{\"list\":\"checked\"}}]}"))
                .isInstanceOf(ConteudoRicoInvalidoException.class);
        assertThatThrownBy(() ->
                validar("{\"ops\":[{\"insert\":\"x\",\"attributes\":{\"script\":\"lateral\"}}]}"))
                .isInstanceOf(ConteudoRicoInvalidoException.class);
    }

    // --- forma do documento -------------------------------------------------

    @Test
    void deveRecusarJsonMalformado() {
        assertThatThrownBy(() -> validar("isto nao e json"))
                .isInstanceOf(ConteudoRicoInvalidoException.class);
    }

    @Test
    void deveRecusarJsonValidoQueNaoEhDelta() {
        assertThatThrownBy(() -> validar("{\"texto\":\"oi\"}"))
                .isInstanceOf(ConteudoRicoInvalidoException.class)
                .hasMessageContaining("ops");
    }

    // --- extracao do texto --------------------------------------------------

    /**
     * O ponto central da escolha por Delta: o tamanho que vale e o do texto, e o JSON
     * ao redor e varias vezes maior que ele.
     */
    @Test
    void deveContarOTextoEscritoENaoASintaxeDoJson() {
        String delta = "{\"ops\":[{\"insert\":\"Ola\",\"attributes\":{\"bold\":true}}]}";

        assertThat(textoDe(delta)).isEqualTo("Ola");
        assertThat(textoDe(delta).length()).isEqualTo(3);
        assertThat(delta.length()).isGreaterThan(40);
    }

    @Test
    void deveJuntarOsTrechosNaOrdemEmQueAparecem() {
        String delta = "{\"ops\":["
                + "{\"insert\":\"A introducao \"},"
                + "{\"insert\":\"precisa\",\"attributes\":{\"italic\":true}},"
                + "{\"insert\":\" de objetivo.\"}"
                + "]}";

        assertThat(textoDe(delta)).isEqualTo("A introducao precisa de objetivo.");
    }
}

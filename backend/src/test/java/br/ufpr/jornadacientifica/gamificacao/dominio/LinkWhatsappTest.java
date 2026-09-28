package br.ufpr.jornadacientifica.gamificacao.dominio;

import org.junit.jupiter.api.Test;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * O link de resgate (RF84): numero e mensagem codificados certo. E o criterio de teste da
 * issue: acentos, aspas e travessao.
 */
class LinkWhatsappTest {

    private final String mensagem = LinkWhatsapp.mensagemDeResgate(
            "Maria Silva", "Ana Souza", "15 min de orientação", 2, "Especialista em Introdução e Fundamentação Teórica");

    @Test
    void mensagemNoFormatoDaIssue() {
        assertThat(mensagem).isEqualTo(
                "Olá, Maria Silva! Sou Ana Souza e conquistei o benefício \"15 min de orientação\" ao concluir "
                        + "a Fase 2 — Especialista em Introdução e Fundamentação Teórica. Podemos agendar?");
    }

    @Test
    void linkComONumeroEAMensagemCodificada() {
        String link = LinkWhatsapp.montar("5541999998888", mensagem);

        assertThat(link).startsWith("https://wa.me/5541999998888?text=");
        // Acento, aspas e travessao em UTF-8.
        assertThat(link).contains("Ol%C3%A1").contains("%2215%20min").contains("%E2%80%94");
    }

    /** O URLEncoder poe "+" no espaco; no wa.me isso chegaria como sinal de mais. */
    @Test
    void espacoViraPorcento20ENaoMais() {
        String link = LinkWhatsapp.montar("5541999998888", mensagem);
        String texto = link.substring(link.indexOf("?text=") + "?text=".length());

        assertThat(texto).doesNotContain("+").contains("%20");
    }

    /** Ida e volta: decodificar o texto do link devolve a mensagem exata. */
    @Test
    void decodificarDevolveAMensagemOriginal() {
        String link = LinkWhatsapp.montar("5541999998888", mensagem);
        String texto = link.substring(link.indexOf("?text=") + "?text=".length());

        assertThat(URLDecoder.decode(texto, StandardCharsets.UTF_8)).isEqualTo(mensagem);
    }
}

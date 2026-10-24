package br.ufpr.jornadacientifica.submissao.dominio;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Teste de dominio puro, sem Spring. So a FORMA do JSON do artigo final. */
class ConteudoArtigoFinalTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    private final UUID origemTitulo = UUID.randomUUID();
    private final UUID origemPalavrasChave = UUID.randomUUID();

    private ObjectNode secao(String chave, UUID origem, String formato, String conteudo) {
        ObjectNode secao = objectMapper.createObjectNode();
        secao.put("chave", chave);
        secao.put("etapaOrigemId", origem.toString());
        secao.put("formato", formato);
        secao.put("conteudo", conteudo);
        return secao;
    }

    private String artigo(ObjectNode... secoes) {
        ObjectNode raiz = objectMapper.createObjectNode();
        ArrayNode lista = raiz.putArray("secoes");
        for (ObjectNode secao : secoes) {
            lista.add(secao);
        }
        return raiz.toString();
    }

    private List<SecaoDoArtigoFinal> ler(String json) {
        return ConteudoArtigoFinal.ler(json, objectMapper);
    }

    @Test
    void deveLerAsSecoesNaOrdemEmQueVieram() {
        String delta = "{\"ops\":[{\"insert\":\"Um titulo\\n\"}]}";
        String json = artigo(
                secao("titulo", origemTitulo, "TEXTO_RICO", delta),
                secao("palavras-chave", origemPalavrasChave, "TEXTO_CURTO", "a, b, c"));

        List<SecaoDoArtigoFinal> secoes = ler(json);

        assertThat(secoes).hasSize(2);
        assertThat(secoes.get(0).chave()).isEqualTo("titulo");
        assertThat(secoes.get(0).etapaOrigemId()).isEqualTo(origemTitulo);
        assertThat(secoes.get(0).formato()).isEqualTo(FormatoConteudo.TEXTO_RICO);
        assertThat(secoes.get(0).conteudo()).isEqualTo(delta);
        assertThat(secoes.get(1).formato()).isEqualTo(FormatoConteudo.TEXTO_CURTO);
        assertThat(secoes.get(1).conteudo()).isEqualTo("a, b, c");
    }

    /** A tela grava o titulo para exibir versoes antigas; o servidor nao depende dele. */
    @Test
    void deveIgnorarCampoAMaisNaSecao() {
        ObjectNode comTitulo = secao("titulo", origemTitulo, "TEXTO_CURTO", "Meu titulo");
        comTitulo.put("titulo", "Título do Artigo");

        assertThat(ler(artigo(comTitulo))).hasSize(1);
    }

    @Test
    void deveRecusarTextoQueNaoEhJson() {
        assertThatThrownBy(() -> ler("isto nao e json"))
                .isInstanceOf(ConteudoArtigoFinalInvalidoException.class);
    }

    @Test
    void deveRecusarArtigoSemSecoes() {
        assertThatThrownBy(() -> ler("{\"secoes\":[]}"))
                .isInstanceOf(ConteudoArtigoFinalInvalidoException.class);
        assertThatThrownBy(() -> ler("{}"))
                .isInstanceOf(ConteudoArtigoFinalInvalidoException.class);
    }

    @Test
    void deveRecusarSecaoSemConteudo() {
        ObjectNode semConteudo = secao("titulo", origemTitulo, "TEXTO_CURTO", "x");
        semConteudo.remove("conteudo");

        assertThatThrownBy(() -> ler(artigo(semConteudo)))
                .isInstanceOf(ConteudoArtigoFinalInvalidoException.class)
                .hasMessageContaining("conteudo");
    }

    @Test
    void deveRecusarEtapaDeOrigemQueNaoEhUuid() {
        ObjectNode origemInvalida = secao("titulo", origemTitulo, "TEXTO_CURTO", "x");
        origemInvalida.put("etapaOrigemId", "nao-e-uuid");

        assertThatThrownBy(() -> ler(artigo(origemInvalida)))
                .isInstanceOf(ConteudoArtigoFinalInvalidoException.class);
    }

    /** ARQUIVOS nao tem texto para o artigo, e um artigo final dentro de outro nao existe. */
    @Test
    void deveRecusarFormatoQueNaoEhDeTexto() {
        assertThatThrownBy(() -> ler(artigo(secao("titulo", origemTitulo, "ARQUIVOS", "x"))))
                .isInstanceOf(ConteudoArtigoFinalInvalidoException.class);
        assertThatThrownBy(() -> ler(artigo(secao("titulo", origemTitulo, "ARTIGO_FINAL", "x"))))
                .isInstanceOf(ConteudoArtigoFinalInvalidoException.class);
    }

    @Test
    void deveRecusarDuasSecoesComAMesmaChave() {
        String json = artigo(
                secao("titulo", origemTitulo, "TEXTO_CURTO", "x"),
                secao("titulo", origemPalavrasChave, "TEXTO_CURTO", "y"));

        assertThatThrownBy(() -> ler(json))
                .isInstanceOf(ConteudoArtigoFinalInvalidoException.class);
    }

    @Test
    void deveRecusarDuasSecoesDaMesmaEtapaDeOrigem() {
        String json = artigo(
                secao("titulo", origemTitulo, "TEXTO_CURTO", "x"),
                secao("outra", origemTitulo, "TEXTO_CURTO", "y"));

        assertThatThrownBy(() -> ler(json))
                .isInstanceOf(ConteudoArtigoFinalInvalidoException.class);
    }
}

package br.ufpr.jornadacientifica.submissao.dominio;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * O UNICO lugar do sistema que entende o JSON do artigo final (formato ARTIGO_FINAL,
 * JC0066, ADR-014). Mesmo papel de ConteudoRico para o Delta.
 *
 * <p><b>A forma do JSON.</b> Uma lista de secoes, na ordem do artigo:
 *
 * <pre>
 * {"secoes":[
 *   {"chave":"titulo","etapaOrigemId":"...","formato":"TEXTO_RICO","conteudo":"{\"ops\":[...]}"},
 *   {"chave":"palavras-chave","etapaOrigemId":"...","formato":"TEXTO_CURTO","conteudo":"a, b, c"}
 * ]}
 * </pre>
 *
 * <p>O conteudo de cada secao e uma String, e nao um objeto aninhado, de proposito: e a
 * mesma String que uma submissao TEXTO_CURTO ou TEXTO_RICO guarda em
 * sub_submissao.conteudo. Assim o modulo artigo le a secao do artigo final exatamente
 * como lia a submissao da etapa de origem, sem um segundo caminho de conversao.
 *
 * <p>Campo a mais numa secao e ignorado. A tela grava o {@code titulo} de cada secao,
 * para mostrar o nome dela ao ler uma versao antiga; o servidor nao depende dele.
 *
 * <p>Aqui so se valida a FORMA. O que depende da etapa de origem (limite de tamanho,
 * Delta valido, citacoes) e validado por SubmissaoService, secao por secao.
 */
public final class ConteudoArtigoFinal {

    private ConteudoArtigoFinal() {
        // classe de funcoes; nao se instancia
    }

    /**
     * Le as secoes do JSON, na ordem em que vieram.
     *
     * @throws ConteudoArtigoFinalInvalidoException se o JSON nao tiver a forma esperada
     */
    public static List<SecaoDoArtigoFinal> ler(String json, ObjectMapper objectMapper) {
        JsonNode raiz;
        try {
            raiz = objectMapper.readTree(json);
        } catch (JsonProcessingException e) {
            throw new ConteudoArtigoFinalInvalidoException("O artigo final enviado nao e um JSON valido.");
        }
        if (raiz == null) {
            throw new ConteudoArtigoFinalInvalidoException("O artigo final enviado esta vazio.");
        }

        JsonNode secoesNode = raiz.get("secoes");
        if (secoesNode == null || !secoesNode.isArray() || secoesNode.isEmpty()) {
            throw new ConteudoArtigoFinalInvalidoException("O artigo final precisa ter ao menos uma secao.");
        }

        List<SecaoDoArtigoFinal> secoes = new ArrayList<>();
        for (JsonNode secaoNode : secoesNode) {
            secoes.add(lerSecao(secaoNode));
        }
        recusarRepetidas(secoes);
        return secoes;
    }

    private static SecaoDoArtigoFinal lerSecao(JsonNode secaoNode) {
        String chave = lerTexto(secaoNode, "chave");
        if (chave.isBlank()) {
            throw new ConteudoArtigoFinalInvalidoException("Uma secao do artigo final esta sem chave.");
        }
        UUID etapaOrigemId = lerEtapaOrigem(secaoNode, chave);
        FormatoConteudo formato = lerFormato(secaoNode, chave);
        String conteudo = lerTexto(secaoNode, "conteudo");
        return new SecaoDoArtigoFinal(chave, etapaOrigemId, formato, conteudo);
    }

    private static String lerTexto(JsonNode secaoNode, String campo) {
        JsonNode valor = secaoNode.get(campo);
        if (valor == null || !valor.isTextual()) {
            throw new ConteudoArtigoFinalInvalidoException(
                    "Uma secao do artigo final esta sem o campo '" + campo + "'.");
        }
        return valor.asText();
    }

    private static UUID lerEtapaOrigem(JsonNode secaoNode, String chave) {
        String texto = lerTexto(secaoNode, "etapaOrigemId");
        try {
            return UUID.fromString(texto);
        } catch (IllegalArgumentException ex) {
            throw new ConteudoArtigoFinalInvalidoException(
                    "A secao '" + chave + "' tem uma etapa de origem invalida.");
        }
    }

    /**
     * So os dois formatos de texto. ARQUIVOS nao tem texto para entrar no artigo, e um
     * ARTIGO_FINAL dentro de outro nao faz sentido.
     */
    private static FormatoConteudo lerFormato(JsonNode secaoNode, String chave) {
        String texto = lerTexto(secaoNode, "formato");
        if (texto.equals(FormatoConteudo.TEXTO_CURTO.name())) {
            return FormatoConteudo.TEXTO_CURTO;
        }
        if (texto.equals(FormatoConteudo.TEXTO_RICO.name())) {
            return FormatoConteudo.TEXTO_RICO;
        }
        throw new ConteudoArtigoFinalInvalidoException(
                "A secao '" + chave + "' tem um formato nao aceito: " + texto + ".");
    }

    /**
     * Duas secoes com a mesma etapa de origem levariam o mesmo texto duas vezes para o
     * artigo, e duas com a mesma chave deixariam ambigua qual delas o "Reimportar" troca.
     */
    private static void recusarRepetidas(List<SecaoDoArtigoFinal> secoes) {
        Set<String> chaves = new HashSet<>();
        Set<UUID> origens = new HashSet<>();
        for (SecaoDoArtigoFinal secao : secoes) {
            if (!chaves.add(secao.chave())) {
                throw new ConteudoArtigoFinalInvalidoException(
                        "A secao '" + secao.chave() + "' aparece mais de uma vez.");
            }
            if (!origens.add(secao.etapaOrigemId())) {
                throw new ConteudoArtigoFinalInvalidoException(
                        "Duas secoes do artigo final vem da mesma etapa.");
            }
        }
    }
}

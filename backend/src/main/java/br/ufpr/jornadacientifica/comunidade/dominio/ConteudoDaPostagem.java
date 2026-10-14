package br.ufpr.jornadacientifica.comunidade.dominio;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.Iterator;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Leitura e validacao do Delta do Quill (ADR-004) no conteudo de uma postagem.
 *
 * <p><b>Por que nao reaproveitar {@code submissao.dominio.ConteudoRico}.</b> Um modulo
 * nao importa o {@code dominio} de outro (ADR-007). Alem disso, as regras sao
 * diferentes: a postagem nao tem citacao nem figura, e o subconjunto de formatos dela
 * e o do RF62.
 *
 * <p><b>Por que validar no servidor se a barra do editor ja e restrita.</b> A barra
 * restringe o que da para CLICAR; so esta validacao restringe o que e GRAVADO. Uma
 * requisicao montada fora da tela poderia mandar um link {@code javascript:...}, que
 * viraria XSS quando outra pessoa abrisse a postagem.
 */
public final class ConteudoDaPostagem {

    /** RF63. Contado no texto, nunca no JSON. */
    public static final int LIMITE_DE_PALAVRAS = 5000;

    /**
     * RF62: negrito, italico, lista e link. E o espelho de FORMATOS_DA_POSTAGEM no
     * frontend (toolbar-academica.ts): se os dois discordarem, a tela deixa formatar e o
     * servidor recusa.
     */
    private static final Set<String> ATRIBUTOS_PERMITIDOS = Set.of("bold", "italic", "list", "link");

    private static final Set<String> VALORES_DE_LISTA = Set.of("ordered", "bullet");

    /**
     * Separador de palavras: qualquer sequencia de espacos, tabs ou quebras de linha.
     * UNICODE_CHARACTER_CLASS faz o \s do Java reconhecer tambem os espacos especiais do
     * Unicode (como o espaco nao separavel), igual ao \s do JavaScript que conta na tela.
     * Sem a flag, um texto colado com esses espacos daria contagens diferentes nos dois
     * lados.
     */
    private static final Pattern SEPARADOR_DE_PALAVRAS = Pattern.compile("\\s+", Pattern.UNICODE_CHARACTER_CLASS);

    private ConteudoDaPostagem() {
        // classe de funcoes; nao se instancia
    }

    /**
     * Confere que o conteudo e um Delta com texto, so com os formatos do RF62, links
     * http(s) e no maximo 5.000 palavras.
     *
     * <p>A armadilha: um editor vazio do Quill nao manda string vazia, manda
     * {@code {"ops":[{"insert":"\n"}]}}. Por isso o teste de "em branco" e feito no texto
     * extraido, e nao no JSON.
     *
     * @throws IllegalArgumentException com a primeira regra que falhou
     */
    public static void validar(String deltaJson, ObjectMapper objectMapper) {
        JsonNode operacoes = lerOperacoes(deltaJson, objectMapper);
        for (JsonNode operacao : operacoes) {
            validarOperacao(operacao);
        }

        // "Em branco" e zero palavras, pela mesma regra do contador: assim um texto so
        // de espacos especiais tambem e recusado, e o botao da tela concorda.
        int palavras = contarPalavras(juntarTexto(operacoes));
        if (palavras == 0) {
            throw new IllegalArgumentException("conteudo e obrigatorio");
        }
        if (palavras > LIMITE_DE_PALAVRAS) {
            throw new IllegalArgumentException(
                    "a postagem tem " + palavras + " palavras; o limite e " + LIMITE_DE_PALAVRAS);
        }
    }

    /** O texto que a pessoa escreveu, sem a sintaxe do JSON. */
    public static String extrairTextoSimples(String deltaJson, ObjectMapper objectMapper) {
        return juntarTexto(lerOperacoes(deltaJson, objectMapper));
    }

    /**
     * Quantas palavras tem o texto. RF63. Palavra e cada trecho entre espacos ou quebras
     * de linha; "artigo-cientifico" conta uma, "artigo cientifico" conta duas.
     */
    public static int contarPalavras(String texto) {
        // Conta so os pedacos nao vazios. O split devolve um pedaco vazio quando o texto
        // comeca com separador, e o strip() do Java nao tira o espaco nao separavel
        // (U+00A0): sem este filtro, " oi" com esse espaco contaria duas palavras.
        int palavras = 0;
        for (String pedaco : SEPARADOR_DE_PALAVRAS.split(texto)) {
            if (!pedaco.isEmpty()) {
                palavras++;
            }
        }
        return palavras;
    }

    private static JsonNode lerOperacoes(String deltaJson, ObjectMapper objectMapper) {
        if (deltaJson == null || deltaJson.isBlank()) {
            throw new IllegalArgumentException("conteudo e obrigatorio");
        }

        JsonNode raiz;
        try {
            raiz = objectMapper.readTree(deltaJson);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("o conteudo enviado nao e um Delta valido");
        }

        JsonNode operacoes = raiz.get("ops");
        if (operacoes == null || !operacoes.isArray()) {
            throw new IllegalArgumentException("o conteudo enviado nao tem a lista 'ops' do Delta");
        }
        return operacoes;
    }

    private static String juntarTexto(JsonNode operacoes) {
        StringBuilder texto = new StringBuilder();
        for (JsonNode operacao : operacoes) {
            JsonNode insert = operacao.get("insert");
            if (insert != null && insert.isTextual()) {
                texto.append(insert.asText());
            }
        }
        return texto.toString();
    }

    private static void validarOperacao(JsonNode operacao) {
        JsonNode insert = operacao.get("insert");
        if (insert == null) {
            throw new IllegalArgumentException("uma operacao do Delta esta sem 'insert'");
        }
        // Insert que nao e texto e um embed (imagem, video, formula). A barra da postagem
        // nao oferece nenhum.
        if (!insert.isTextual()) {
            throw new IllegalArgumentException("a postagem aceita so texto; imagem e outros embutidos ficam de fora");
        }

        JsonNode atributos = operacao.get("attributes");
        if (atributos == null) {
            return;
        }
        Iterator<String> nomes = atributos.fieldNames();
        while (nomes.hasNext()) {
            String nome = nomes.next();
            if (!ATRIBUTOS_PERMITIDOS.contains(nome)) {
                throw new IllegalArgumentException("formatacao nao permitida na postagem: " + nome);
            }
            validarValor(nome, atributos.get(nome));
        }
    }

    private static void validarValor(String nome, JsonNode valor) {
        if (nome.equals("list") && !VALORES_DE_LISTA.contains(valor.asText())) {
            throw new IllegalArgumentException("tipo de lista nao permitido: " + valor.asText());
        }
        if (nome.equals("link") && !ehLinkSeguro(valor.asText())) {
            throw new IllegalArgumentException("link precisa comecar com http:// ou https://");
        }
    }

    /**
     * So http e https (decisao de 14/10/2026). Barra javascript:, data:, file: e
     * qualquer outro esquema. A comparacao ignora maiusculas porque "HTTPS://" tambem e
     * um endereco valido.
     */
    private static boolean ehLinkSeguro(String url) {
        String minusculo = url.strip().toLowerCase(Locale.ROOT);
        return minusculo.startsWith("http://") || minusculo.startsWith("https://");
    }
}

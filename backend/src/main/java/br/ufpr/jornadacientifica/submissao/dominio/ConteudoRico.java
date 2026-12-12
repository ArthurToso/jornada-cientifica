package br.ufpr.jornadacientifica.submissao.dominio;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

/**
 * O UNICO lugar do sistema que entende o formato Delta do Quill.
 *
 * <p><b>Por que Delta e nao HTML.</b> O conteudo escrito na Fase 2 vira LaTeX na
 * Fase 5. Um Delta e uma lista plana de operacoes, entao converter para LaTeX e uma
 * varredura linear. HTML exigiria um parser (jsoup), recursao sobre arvore com
 * aninhamento arbitrario, e sanitizacao em todo lugar que exibisse o texto — o
 * professor renderiza no navegador dele conteudo que o aluno escreveu.
 *
 * <p><b>A forma de um Delta.</b> E um objeto com uma lista {@code ops}; cada op tem
 * um {@code insert} (texto) e um {@code attributes} opcional:
 *
 * <pre>
 * {"ops":[
 *   {"insert":"Um trecho "},
 *   {"insert":"em negrito","attributes":{"bold":true}},
 *   {"insert":"\n"},
 *   {"insert":"Item da lista"},
 *   {"insert":"\n","attributes":{"list":"bullet"}}
 * ]}
 * </pre>
 *
 * <p><b>A armadilha do Delta:</b> formato de BLOCO (lista, citacao) nao fica no texto
 * do paragrafo — fica nos atributos do {@code \n} que FECHA o paragrafo. E a
 * convencao mais estranha do formato e a que mais confunde quem escreve o conversor
 * depois. Formato de trecho (negrito, italico) fica no proprio insert de texto.
 *
 * <p><b>Por que validar no servidor se a toolbar ja e restrita.</b> A toolbar
 * restringe a TELA; so esta validacao restringe o DADO. Uma requisicao forjada
 * gravaria um atributo fora da lista abaixo, e o conversor da Fase 5 quebraria na
 * pior hora possivel — em cima de submissao ja entregue, que e imutavel (regra 1) e
 * nao pode ser corrigida no lugar.
 */
public final class ConteudoRico {

    /**
     * Formatos aceitos, exatamente os da toolbar. Cada um tem traducao conhecida para
     * LaTeX na Fase 5: bold -> \textbf, italic -> \textit, script -> \textsubscript e
     * \textsuperscript, list -> enumerate/itemize, blockquote -> quote, link -> \href.
     *
     * Ficam de fora, de proposito, cor de fonte, tamanho, alinhamento, titulo e
     * imagem: nao tem sentido no corpo de um artigo cientifico, onde a formatacao e
     * do template e nao do autor.
     */
    private static final Set<String> ATRIBUTOS_PERMITIDOS =
            Set.of("bold", "italic", "script", "list", "blockquote", "link", "citacao");

    private static final Set<String> VALORES_DE_SCRIPT = Set.of("sub", "super");
    private static final Set<String> VALORES_DE_LISTA = Set.of("ordered", "bullet");

    private ConteudoRico() {
        // classe de funcoes; nao se instancia
    }

    /**
     * Verifica que o JSON e um Delta bem formado e que so usa os formatos da toolbar.
     *
     * @throws ConteudoRicoInvalidoException se nao for
     */
    public static void validar(String deltaJson, ObjectMapper objectMapper) {
        JsonNode operacoes = lerOperacoes(deltaJson, objectMapper);
        for (JsonNode operacao : operacoes) {
            validarOperacao(operacao);
        }
    }

    /**
     * O texto puro que o aluno escreveu, sem a sintaxe do JSON.
     *
     * E ele que conta para os limites de tamanho da etapa. Usar
     * {@code deltaJson.length()} contaria chaves, aspas e nomes de atributo — o
     * minimo e o maximo configurados na etapa viravam ficcao.
     */
    public static String extrairTextoSimples(String deltaJson, ObjectMapper objectMapper) {
        JsonNode operacoes = lerOperacoes(deltaJson, objectMapper);

        StringBuilder texto = new StringBuilder();
        for (JsonNode operacao : operacoes) {
            JsonNode insert = operacao.get("insert");
            // insert que nao e texto seria um embed (imagem, formula). A toolbar nao
            // oferece nenhum e validar() ja teria recusado; aqui so nao somamos nada.
            if (insert != null && insert.isTextual()) {
                texto.append(insert.asText());
            }
        }
        return texto.toString();
    }

    public static Set<UUID> extrairReferencias(String deltaJson, ObjectMapper objectMapper) {
        Set<UUID> ids = new LinkedHashSet<>();
        for (JsonNode operacao : lerOperacoes(deltaJson, objectMapper)) {
            JsonNode citacao = operacao.path("attributes").path("citacao");
            if (!citacao.isMissingNode()) {
                ids.add(UUID.fromString(citacao.asText()));
            }
        }
        return ids;
    }

    private static JsonNode lerOperacoes(String deltaJson, ObjectMapper objectMapper) {
        JsonNode raiz;
        try {
            raiz = objectMapper.readTree(deltaJson);
        } catch (JsonProcessingException e) {
            throw new ConteudoRicoInvalidoException("O conteudo enviado nao e um Delta valido.");
        }

        JsonNode operacoes = raiz.get("ops");
        if (operacoes == null || !operacoes.isArray()) {
            throw new ConteudoRicoInvalidoException("O conteudo enviado nao tem a lista 'ops' do Delta.");
        }
        return operacoes;
    }

    private static void validarOperacao(JsonNode operacao) {
        JsonNode insert = operacao.get("insert");
        if (insert == null) {
            throw new ConteudoRicoInvalidoException("Uma operacao do Delta esta sem 'insert'.");
        }
        if (!insert.isTextual()) {
            // Embed: o unico aceito e a figura do botao "Inserir figura". Imagem colada,
            // video e formula a Fase 5 nao saberia converter — melhor recusar na entrada.
            validarFigura(insert);
            return;
        }

        JsonNode atributos = operacao.get("attributes");
        if (atributos == null) {
            return;
        }
        if (atributos.has("citacao") && (!"[ref]".equals(insert.asText()) || atributos.size() != 1)) {
            throw new ConteudoRicoInvalidoException("Citacao precisa ser um marcador isolado.");
        }

        Iterator<String> nomes = atributos.fieldNames();
        while (nomes.hasNext()) {
            String nome = nomes.next();
            if (!ATRIBUTOS_PERMITIDOS.contains(nome)) {
                throw new ConteudoRicoInvalidoException("Formatacao nao permitida neste editor: " + nome + ".");
            }
            validarValorDoAtributo(nome, atributos.get(nome));
        }
    }

    /**
     * O Quill grava todo embed como { "nome do blot": valor }. O blot da figura se chama
     * "figura" (FiguraBlot, em editor-rico.ts) e o valor dele e { "figuraId": "uuid" }, entao
     * o Delta chega como {"insert": {"figura": {"figuraId": "..."}}}. Antes esta validacao
     * procurava figuraId direto no insert, e todo envio com figura era recusado.
     */
    private static void validarFigura(JsonNode insert) {
        JsonNode figura = insert.get("figura");
        if (figura == null || !figura.isObject() || insert.size() != 1) {
            throw new ConteudoRicoInvalidoException("Este editor so aceita figura inserida pelo botao Inserir figura.");
        }
        JsonNode figuraId = figura.get("figuraId");
        if (figuraId == null || !figuraId.isTextual()) {
            throw new ConteudoRicoInvalidoException("A figura precisa de um identificador.");
        }
        try {
            UUID.fromString(figuraId.asText());
        } catch (IllegalArgumentException ex) {
            throw new ConteudoRicoInvalidoException("O identificador da figura e invalido.");
        }
    }

    private static void validarValorDoAtributo(String nome, JsonNode valor) {
        if (nome.equals("citacao")) {
            try {
                UUID id = UUID.fromString(valor.asText());
                if (!id.toString().equals(valor.asText())) {
                    throw new IllegalArgumentException("UUID não canônico.");
                }
            } catch (IllegalArgumentException ex) {
                throw new ConteudoRicoInvalidoException("O identificador da citacao e invalido.");
            }
        }
        if (nome.equals("script") && !VALORES_DE_SCRIPT.contains(valor.asText())) {
            throw new ConteudoRicoInvalidoException("Valor invalido para sub/sobrescrito.");
        }
        if (nome.equals("list") && !VALORES_DE_LISTA.contains(valor.asText())) {
            throw new ConteudoRicoInvalidoException("Valor invalido para lista.");
        }
        if (nome.equals("link") && !ehLinkAceitavel(valor.asText())) {
            throw new ConteudoRicoInvalidoException("Link precisa comecar com http:// ou https://.");
        }
    }

    /**
     * Sem esta checagem passaria um link {@code javascript:...}, que viraria XSS
     * assim que o Quill em modo leitura desenhasse o conteudo na tela do professor.
     */
    private static boolean ehLinkAceitavel(String url) {
        return url.startsWith("http://") || url.startsWith("https://");
    }
}

package br.ufpr.jornadacientifica.comunidade.dominio;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Leitura do Delta do Quill (ADR-004) no conteudo de uma postagem.
 *
 * <p><b>Por que nao reaproveitar {@code submissao.dominio.ConteudoRico}.</b> Um modulo
 * nao importa o {@code dominio} de outro (ADR-007). Alem disso, as regras sao
 * diferentes: a postagem nao tem citacao nem figura, e o subconjunto de formatos dela
 * (negrito, italico, lista e link) e o do RF62.
 *
 * <p>Nesta fatia (JC0058) so se confere que o JSON e um Delta e que ha texto de
 * verdade. A lista de formatos aceitos e o limite de 5.000 palavras entram na JC0061.
 */
public final class ConteudoDaPostagem {

    private ConteudoDaPostagem() {
        // classe de funcoes; nao se instancia
    }

    /**
     * Confere que o conteudo e um Delta com algum texto.
     *
     * <p>A armadilha: um editor vazio do Quill nao manda string vazia, manda
     * {@code {"ops":[{"insert":"\n"}]}}. Por isso o teste de "em branco" e feito no texto
     * extraido, e nao no JSON.
     *
     * @throws IllegalArgumentException se nao for Delta ou se nao tiver texto
     */
    public static void validar(String deltaJson, ObjectMapper objectMapper) {
        String texto = extrairTextoSimples(deltaJson, objectMapper);
        if (texto.isBlank()) {
            throw new IllegalArgumentException("conteudo e obrigatorio");
        }
    }

    /** O texto que a pessoa escreveu, sem a sintaxe do JSON. */
    public static String extrairTextoSimples(String deltaJson, ObjectMapper objectMapper) {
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

        StringBuilder texto = new StringBuilder();
        for (JsonNode operacao : operacoes) {
            JsonNode insert = operacao.get("insert");
            if (insert != null && insert.isTextual()) {
                texto.append(insert.asText());
            }
        }
        return texto.toString();
    }
}

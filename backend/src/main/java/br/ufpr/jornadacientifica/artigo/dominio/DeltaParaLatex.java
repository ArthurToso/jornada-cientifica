package br.ufpr.jornadacientifica.artigo.dominio;

import br.ufpr.jornadacientifica.submissao.SubmissaoFacade;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.List;

/** Converte o vocabulário fechado do Delta do Quill para texto LaTeX seguro. */
public final class DeltaParaLatex {

    private DeltaParaLatex() {
    }

    public static String converter(String deltaJson, ObjectMapper objectMapper) {
        SubmissaoFacade.validarConteudoRico(deltaJson, objectMapper);

        JsonNode raiz;
        try {
            raiz = objectMapper.readTree(deltaJson);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Delta invalido.", e);
        }

        StringBuilder saida = new StringBuilder();
        StringBuilder linha = new StringBuilder();
        String ambienteAberto = null;
        JsonNode operacoes = raiz.get("ops");

        for (JsonNode operacao : operacoes) {
            JsonNode insercaoNode = operacao.get("insert");
            if (insercaoNode.isObject()) {
                // A figura nao e desenhada aqui. O ExportacaoArtigoService poe todas as
                // figuras da etapa no fim da secao, com legenda (\caption), do mesmo jeito
                // que o preview faz. Desenhar aqui tambem faria a imagem sair duas vezes.
                continue;
            }
            String insercao = insercaoNode.asText();
            JsonNode atributos = operacao.get("attributes");
            List<String> partes = dividirPreservandoQuebra(insercao);

            for (int indice = 0; indice < partes.size(); indice++) {
                String parte = partes.get(indice);
                boolean quebra = indice < partes.size() - 1;
                if (!parte.isEmpty()) {
                    linha.append(formatarTrecho(parte, atributos));
                }
                if (quebra) {
                    String ambiente = ambienteDoBloco(atributos);
                    if (ambiente != null && !ambiente.equals(ambienteAberto)) {
                        if (ambienteAberto != null) {
                            saida.append("\\end{").append(ambienteAberto).append("}\n");
                        }
                        saida.append("\\begin{").append(ambiente).append("}\n");
                        ambienteAberto = ambiente;
                    } else if (ambiente == null && ambienteAberto != null) {
                        saida.append("\\end{").append(ambienteAberto).append("}\n");
                        ambienteAberto = null;
                    }

                    if ("itemize".equals(ambiente) || "enumerate".equals(ambiente)) {
                        saida.append("\\item ").append(linha).append("\n");
                    } else if ("quote".equals(ambiente)) {
                        saida.append(linha).append("\n");
                    } else {
                        saida.append(linha).append("\n\n");
                    }
                    linha.setLength(0);
                }
            }
        }

        if (ambienteAberto != null) {
            saida.append(linha);
            saida.append("\n\\end{").append(ambienteAberto).append("}\n");
        } else if (!linha.isEmpty()) {
            saida.append(linha);
        }
        return saida.toString().trim();
    }

    /**
     * Versao de uma linha so, para o titulo do artigo, que vai dentro de \title{...}.
     *
     * Por que nao reaproveitar converter(): ele separa paragrafos com linha em branco,
     * e o \title do LaTeX nao aceita paragrafo — "Paragraph ended before \title was
     * complete" e o PDF nao sai. Aqui toda quebra vira um espaco, e o que e de bloco
     * (lista, citacao em bloco, figura) e ignorado. A barra do titulo no frontend ja
     * nao oferece nada disso; este metodo so garante que um Delta colado de outro
     * lugar nao quebre a compilacao.
     */
    public static String converterEmLinha(String deltaJson, ObjectMapper objectMapper) {
        SubmissaoFacade.validarConteudoRico(deltaJson, objectMapper);

        JsonNode raiz;
        try {
            raiz = objectMapper.readTree(deltaJson);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Delta invalido.", e);
        }

        StringBuilder saida = new StringBuilder();
        for (JsonNode operacao : raiz.get("ops")) {
            JsonNode insercaoNode = operacao.get("insert");
            if (insercaoNode.isObject()) {
                continue;
            }
            String insercao = insercaoNode.asText();
            JsonNode atributos = operacao.get("attributes");
            List<String> partes = dividirPreservandoQuebra(insercao);
            for (int indice = 0; indice < partes.size(); indice++) {
                String parte = partes.get(indice);
                if (!parte.isEmpty()) {
                    saida.append(formatarTrecho(parte, atributos));
                }
                boolean quebra = indice < partes.size() - 1;
                if (quebra) {
                    saida.append(' ');
                }
            }
        }
        return saida.toString().trim();
    }

    private static List<String> dividirPreservandoQuebra(String texto) {
        List<String> partes = new ArrayList<>();
        int inicio = 0;
        for (int indice = 0; indice < texto.length(); indice++) {
            if (texto.charAt(indice) == '\n') {
                partes.add(texto.substring(inicio, indice));
                inicio = indice + 1;
            }
        }
        partes.add(texto.substring(inicio));
        return partes;
    }

    private static String formatarTrecho(String trecho, JsonNode atributos) {
        if (atributos != null && atributos.has("citacao")) {
            return "\\cite{ref" + atributos.get("citacao").asText().replace("-", "") + "}";
        }
        String resultado = escapar(trecho);
        if (atributos == null) {
            return resultado;
        }
        if (atributos.has("link")) {
            resultado = "\\href{" + escaparUrl(atributos.get("link").asText()) + "}{" + resultado + "}";
        }
        if (atributos.path("script").asText().equals("sub")) {
            resultado = "\\textsubscript{" + resultado + "}";
        }
        if (atributos.path("script").asText().equals("super")) {
            resultado = "\\textsuperscript{" + resultado + "}";
        }
        if (atributos.path("italic").asBoolean(false)) {
            resultado = "\\textit{" + resultado + "}";
        }
        if (atributos.path("bold").asBoolean(false)) {
            resultado = "\\textbf{" + resultado + "}";
        }
        return resultado;
    }

    private static String ambienteDoBloco(JsonNode atributos) {
        if (atributos == null) {
            return null;
        }
        String lista = atributos.path("list").asText();
        if ("bullet".equals(lista)) {
            return "itemize";
        }
        if ("ordered".equals(lista)) {
            return "enumerate";
        }
        if (atributos.path("blockquote").asBoolean(false)) {
            return "quote";
        }
        return null;
    }

    private static String escapar(String texto) {
        StringBuilder resultado = new StringBuilder();
        for (int indice = 0; indice < texto.length(); indice++) {
            char caractere = texto.charAt(indice);
            switch (caractere) {
                case '\\' -> resultado.append("\\textbackslash{}");
                case '#' -> resultado.append("\\#");
                case '$' -> resultado.append("\\$");
                case '%' -> resultado.append("\\%");
                case '&' -> resultado.append("\\&");
                case '_' -> resultado.append("\\_");
                case '{' -> resultado.append("\\{");
                case '}' -> resultado.append("\\}");
                case '~' -> resultado.append("\\textasciitilde{}");
                case '^' -> resultado.append("\\textasciicircum{}");
                default -> resultado.append(caractere);
            }
        }
        return resultado.toString();
    }

    private static String escaparUrl(String url) {
        return url.replace("\\", "\\textbackslash{}").replace("{", "\\{").replace("}", "\\}");
    }
}

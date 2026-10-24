package br.ufpr.jornadacientifica.submissao.dominio;

import java.util.UUID;

/**
 * Uma secao do artigo final, ja lida do JSON por ConteudoArtigoFinal.
 *
 * etapaOrigemId aponta para a etapa de onde a secao veio (Introducao, Metodologia...).
 * E por ela que valem os limites de tamanho da secao e que as figuras sao encontradas.
 * conteudo segue o formato: texto puro em TEXTO_CURTO, Delta do Quill em TEXTO_RICO.
 */
public record SecaoDoArtigoFinal(String chave, UUID etapaOrigemId, FormatoConteudo formato, String conteudo) {
}

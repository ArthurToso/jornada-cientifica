package br.ufpr.jornadacientifica.submissao.api;

import java.util.UUID;

/**
 * Uma secao do artigo final, para outros modulos (hoje, o artigo). formato e
 * "TEXTO_CURTO" ou "TEXTO_RICO" e diz como ler conteudo, igual a SubmissaoDTO.
 */
public record SecaoDoArtigoFinalDTO(String chave, UUID etapaOrigemId, String formato, String conteudo) {
}

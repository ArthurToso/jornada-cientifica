package br.ufpr.jornadacientifica.artigo.aplicacao;

/**
 * Uma secao do artigo e a etapa de onde ela vem: a fase pela ordem e a etapa pelo
 * nome. O nome da etapa tambem e o titulo da secao no preview e no LaTeX.
 *
 * A lista completa, na ordem do artigo, mora em MontagemArtigoService.secoesDoArtigo —
 * o unico lugar que sabe quais secoes o artigo tem.
 */
record DefinicaoDeSecao(String chave, int ordemDaFase, String nomeDaEtapa) {
}

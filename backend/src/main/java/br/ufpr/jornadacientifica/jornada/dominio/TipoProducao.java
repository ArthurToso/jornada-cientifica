package br.ufpr.jornadacientifica.jornada.dominio;

/**
 * Formato da producao esperada numa etapa. Esta semana so TEXTO_CURTO tem validacao
 * de conteudo implementada (em submissao) — TEXTO_RICO e ARQUIVOS ja existem aqui e no
 * banco para nao exigir migration quando forem implementados.
 */
public enum TipoProducao {
    TEXTO_CURTO,
    TEXTO_RICO,
    ARQUIVOS
}

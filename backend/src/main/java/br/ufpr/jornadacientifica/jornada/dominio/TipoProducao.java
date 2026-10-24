package br.ufpr.jornadacientifica.jornada.dominio;

/**
 * Formato da producao esperada numa etapa. Quem valida o conteudo de cada um e o
 * modulo submissao (SubmissaoService), que conhece estes valores so como String.
 */
public enum TipoProducao {
    TEXTO_CURTO,
    TEXTO_RICO,
    ARQUIVOS,

    /**
     * O artigo completo, uma secao por etapa de origem, cada uma com o proprio conteudo.
     * So a etapa "Edicao final do artigo" da Fase 5 usa. JC0066, ADR-014.
     */
    ARTIGO_FINAL
}

package br.ufpr.jornadacientifica.submissao.dominio;

/**
 * Como o conteudo de uma submissao deve ser lido.
 *
 * Os valores repetem os de {@code jornada.dominio.TipoProducao} de proposito, em vez de
 * reusar aquele enum: {@code submissao} nao pode importar {@code dominio} de outro
 * modulo (secao 5 do CLAUDE.md). E a mesma razao pela qual SubmissaoService compara
 * EtapaDTO.tipoProducao() como String — o valor atravessa a fronteira como dado, nunca
 * como tipo.
 *
 * O formato fica gravado na submissao, e nao so na etapa, porque a etapa e configuravel
 * em banco (RNF14). Se o professor trocar o tipo de producao de uma etapa, as
 * submissoes ja enviadas continuam sendo lidas do jeito certo.
 */
public enum FormatoConteudo {

    /** Texto simples, sem formatacao. O titulo do artigo, na Fase 1. */
    TEXTO_CURTO,

    /** Delta do Quill (JSON). Introducao e Fundamentacao Teorica, na Fase 2. */
    TEXTO_RICO,

    /** A producao sao os arquivos anexados, e nao ha texto. PDFs de referencia. */
    ARQUIVOS,

    /**
     * JSON com as secoes do artigo final, cada uma apontando para a etapa de origem e
     * guardando o proprio texto (curto ou Delta). Quem entende esse JSON e
     * ConteudoArtigoFinal. Edicao final da Fase 5, JC0066, ADR-014.
     */
    ARTIGO_FINAL
}

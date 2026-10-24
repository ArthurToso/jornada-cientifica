package br.ufpr.jornadacientifica.artigo.api;

import java.util.UUID;

/**
 * Uma secao no editor da edicao final.
 *
 * formato/conteudo e o texto que o editor abre: o da ultima versao enviada do artigo
 * final, ou, na primeira vez, o da etapa de origem. formatoDeOrigem/conteudoDeOrigem e
 * sempre o valor do momento atual da etapa de origem — e o que o botao "Reimportar"
 * coloca no lugar. Os limites sao os da etapa de origem (ADR-014).
 */
public record SecaoEdicaoFinalDTO(
        String chave,
        String titulo,
        UUID etapaOrigemId,
        String formato,
        String conteudo,
        String formatoDeOrigem,
        String conteudoDeOrigem,
        Integer tamanhoMinimo,
        Integer tamanhoMaximo) {
}

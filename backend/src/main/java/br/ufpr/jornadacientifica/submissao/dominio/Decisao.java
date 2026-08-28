package br.ufpr.jornadacientifica.submissao.dominio;

/**
 * Decisao do professor sobre uma submissao. Enum interno de submissao — o equivalente
 * publico, usado na fronteira com jornada, e
 * {@link br.ufpr.jornadacientifica.jornada.api.DecisaoAvaliacao}.
 */
public enum Decisao {
    APROVADO,
    REVISAO_NECESSARIA
}

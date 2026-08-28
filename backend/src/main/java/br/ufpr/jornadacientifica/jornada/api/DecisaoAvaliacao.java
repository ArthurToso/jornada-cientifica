package br.ufpr.jornadacientifica.jornada.api;

/**
 * Decisao do professor sobre uma submissao. Usado como parametro de
 * JornadaFacade.registrarAvaliacao — mora em api/ (nao em dominio/) porque e o tipo
 * usado pelo modulo que chama a Facade de fora (submissao).
 */
public enum DecisaoAvaliacao {
    APROVADO,
    REVISAO_NECESSARIA
}

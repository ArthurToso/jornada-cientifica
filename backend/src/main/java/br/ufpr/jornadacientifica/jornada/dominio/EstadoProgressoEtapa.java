package br.ufpr.jornadacientifica.jornada.dominio;

/**
 * Estado do aluno numa etapa especifica. Diagrama completo na secao 10 do CLAUDE.md.
 */
public enum EstadoProgressoEtapa {
    NAO_INICIADA,
    EM_ANDAMENTO,
    EM_ANALISE,
    APROVADA,
    REVISAO_NECESSARIA
}

package br.ufpr.jornadacientifica.turma.dominio;

/**
 * Situacao de uma matricula. Desmatricular um aluno nao apaga a linha: leva de
 * ATIVA para INATIVA, e rematricular faz o caminho de volta.
 */
public enum EstadoMatricula {
    ATIVA,
    INATIVA
}

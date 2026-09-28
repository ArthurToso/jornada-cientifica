package br.ufpr.jornadacientifica.gamificacao.dominio;

/**
 * O que o professor fez com o uso de um beneficio concedido (RF78). Os valores
 * espelham o CHECK de gam_uso_de_beneficio.acao (V28).
 */
public enum AcaoDeUso {
    /** Marcou que o aluno ja usou o beneficio. */
    MARCADO,
    /** Desfez uma marcacao errada. O registro da marcacao continua no historico. */
    DESFEITO
}

package br.ufpr.jornadacientifica.notificacao.dominio;

/**
 * O que a notificacao avisa. Os valores espelham o CHECK de ntf_notificacao.tipo (V20):
 * tipo novo exige migration nova junto com a constante.
 *
 * A proxima entra com a issue que a pede: beneficio (JC0085).
 */
public enum TipoNotificacao {
    AVALIACAO_APROVADA,
    AVALIACAO_REVISAO,
    /** Para o professor: um aluno dele enviou uma versao (JC0083, RF80; CHECK na V21). */
    ENTREGA_RECEBIDA,
    /** Para o aluno: foi matriculado ou rematriculado numa turma (JC0084, RF81; CHECK na V22). */
    MATRICULA_REALIZADA,
    /** Para o aluno: alcancou um nivel novo (JC0086, RF36; CHECK na V23). */
    NIVEL_ALCANCADO
}

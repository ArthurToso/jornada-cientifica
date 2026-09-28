package br.ufpr.jornadacientifica.notificacao.dominio;

/**
 * O que a notificacao avisa. Os valores espelham o CHECK de ntf_notificacao.tipo (V20,
 * recriado a cada tipo novo): tipo novo exige migration nova junto com a constante.
 */
public enum TipoNotificacao {
    AVALIACAO_APROVADA,
    AVALIACAO_REVISAO,
    /** Para o professor: um aluno dele enviou uma versao (JC0083, RF80; CHECK na V21). */
    ENTREGA_RECEBIDA,
    /** Para o aluno: foi matriculado ou rematriculado numa turma (JC0084, RF81; CHECK na V22). */
    MATRICULA_REALIZADA,
    /** Para o aluno: alcancou um nivel novo (JC0086, RF36; CHECK na V23). */
    NIVEL_ALCANCADO,
    /** Para o aluno: ganhou um beneficio ao concluir uma fase (JC0085, RF82; CHECK na V29). */
    BENEFICIO_CONCEDIDO
}

package br.ufpr.jornadacientifica.notificacao.dominio;

/**
 * O que a notificacao avisa. Os valores espelham o CHECK de ntf_notificacao.tipo (V20):
 * tipo novo exige migration nova junto com a constante.
 *
 * As proximas entram com as issues que as pedem: matricula (JC0084), beneficio (JC0085)
 * e subida de nivel (JC0086).
 */
public enum TipoNotificacao {
    AVALIACAO_APROVADA,
    AVALIACAO_REVISAO,
    /** Para o professor: um aluno dele enviou uma versao (JC0083, RF80; CHECK na V21). */
    ENTREGA_RECEBIDA
}

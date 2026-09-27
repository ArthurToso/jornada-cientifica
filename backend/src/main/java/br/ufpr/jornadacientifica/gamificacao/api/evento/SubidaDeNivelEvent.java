package br.ufpr.jornadacientifica.gamificacao.api.evento;

import java.util.UUID;

/**
 * Publicado uma vez por nivel que o aluno alcanca (RF36). Um credito grande que pula
 * dois degraus publica dois eventos.
 *
 * Mora em api/evento/ porque quem escuta e outro modulo: notificacao, que poe o aviso
 * no sino (ADR-010). A gamificacao continua sem importar ninguem que a importe de volta.
 *
 * Leva o alunoId, e nao so o jornadaId com que a gamificacao trabalha: a central avisa
 * usuarios. Quem publica resolve o dado (pela JornadaFacade), para quem escuta nao
 * precisar consultar outro modulo — o mesmo padrao do SubmissaoRegistradaEvent.
 *
 * nivelId e a origem do aviso: cada nivel e alcancado uma vez por aluno, entao a
 * UNIQUE (destinatario, tipo, origem) da central repete a regra que a antiga
 * gam_notificacao_nivel tinha em (jornada_id, nivel_numero).
 */
public record SubidaDeNivelEvent(
        UUID alunoId,
        UUID nivelId,
        int nivelNumero,
        String nivelNome) {
}

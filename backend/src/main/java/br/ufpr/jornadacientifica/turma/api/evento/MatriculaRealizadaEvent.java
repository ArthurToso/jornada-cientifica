package br.ufpr.jornadacientifica.turma.api.evento;

import java.util.UUID;

/**
 * Publicado a cada matricula que fica ATIVA: a primeira vez numa turma e cada
 * rematricula (RF81).
 *
 * Mora em api/evento/ porque quem escuta e outro modulo: notificacao, que avisa o
 * aluno de que a jornada foi liberada (ADR-010). Publicar nao importa ninguem, entao
 * turma continua dependendo so de identidade (ADR-006).
 *
 * eventoId existe por causa da rematricula. Rematricular na mesma turma reaproveita a
 * MESMA linha de trm_matricula, entao o matriculaId se repete; se ele fosse a origem
 * do aviso, a UNIQUE (destinatario, tipo, origem) da central barraria o aviso novo.
 * Cada matricula ganha um eventoId proprio: o mesmo evento reentregue tem o mesmo id
 * e nao duplica, e uma rematricula e um evento novo.
 *
 * Leva o codigo e o nome da turma prontos, para quem escuta montar o texto sem
 * consultar a turma (ADR-010 secao 3).
 */
public record MatriculaRealizadaEvent(
        UUID eventoId,
        UUID matriculaId,
        UUID alunoId,
        String turmaCodigo,
        String turmaNome) {
}

package br.ufpr.jornadacientifica.submissao.api.evento;

import java.time.Instant;
import java.util.UUID;

/**
 * Publicado a cada submissao registrada, em qualquer versao, de texto ou de arquivos
 * (RF80).
 *
 * Mora em api/evento/ porque quem escuta e outro modulo: notificacao, que avisa o
 * professor de que ha entrega para avaliar (ADR-010).
 *
 * Leva o professor e o nome do aluno ja resolvidos, para quem escuta montar o aviso sem
 * consultar turma nem identidade — o mesmo principio do SubmissaoAvaliadaEvent, que leva
 * o nome da etapa pronto.
 *
 * professorId e NULO quando o aluno nao tem turma ativa: nao ha quem avaliar (ADR-006
 * secao 5), e quem escuta nao deve avisar ninguem. Na pratica quase nao acontece, porque
 * aluno sem turma recebe 409 antes de conseguir enviar.
 */
public record SubmissaoRegistradaEvent(
        UUID submissaoId,
        UUID alunoId,
        String alunoNome,
        UUID professorId,
        UUID etapaId,
        String etapaNome,
        int numeroVersao,
        Instant enviadaEm) {
}

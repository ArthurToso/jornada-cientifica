package br.ufpr.jornadacientifica.submissao.api.evento;

import java.time.Instant;
import java.util.UUID;

/**
 * Publicado em TODA avaliacao do professor, aprovada ou com revisao pedida (RF29).
 *
 * Mora em api/evento/ pelo mesmo motivo do SubmissaoAprovadaEvent: quem escuta e outro
 * modulo (notificacao, que avisa o aluno), e nenhum modulo importa o dominio de outro.
 *
 * Nao substitui o SubmissaoAprovadaEvent. Aquele so sai na PRIMEIRA aprovacao, porque e a
 * guarda do XP (regra 3). Este sai sempre: o aluno precisa saber de toda avaliacao,
 * inclusive de uma reaprovacao e de um pedido de revisao.
 *
 * Leva o nome da etapa e a fase ja resolvidos, para quem escuta montar o aviso sem
 * consultar a jornada. decisao e o nome do enum (APROVADO ou REVISAO_NECESSARIA), como
 * texto: o enum de submissao mora em dominio e nao pode sair do modulo.
 */
public record SubmissaoAvaliadaEvent(
        UUID submissaoId,
        UUID alunoId,
        UUID etapaId,
        String etapaNome,
        UUID faseId,
        String decisao,
        Instant avaliadaEm) {
}

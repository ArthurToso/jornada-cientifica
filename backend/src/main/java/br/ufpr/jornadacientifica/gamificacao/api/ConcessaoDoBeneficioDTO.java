package br.ufpr.jornadacientifica.gamificacao.api;

import java.time.Instant;
import java.util.UUID;

/**
 * Um aluno que recebeu o beneficio, como o professor dono o ve (RF78).
 *
 * Nome e e-mail vem da IdentidadeFacade (dependencia gamificacao -> identidade, ADR-009).
 * utilizadoEm nulo quer dizer disponivel. podeMarcar diz se o professor ainda ensina o
 * aluno: quem trocou de turma continua aparecendo, mas so o professor atual dele marca.
 */
public record ConcessaoDoBeneficioDTO(
        UUID concessaoId,
        UUID alunoId,
        String nomeDoAluno,
        String emailDoAluno,
        Instant concedidoEm,
        Instant utilizadoEm,
        boolean podeMarcar) {
}

package br.ufpr.jornadacientifica.gamificacao.api.evento;

import java.util.UUID;

/**
 * Publicado a cada beneficio concedido a um aluno (RF82). Concluir uma fase com dois
 * beneficios ativos publica dois eventos.
 *
 * Mora em api/evento/ porque quem escuta e outro modulo: notificacao, que poe o aviso
 * no sino (ADR-010). Leva o titulo do beneficio e o nome da fase prontos, para quem
 * escuta montar o texto sem consultar ninguem (ADR-010 secao 3).
 *
 * concessaoId e a origem do aviso: cada concessao e unica por aluno e beneficio e nunca
 * e recriada, entao o mesmo evento repetido nao duplica o aviso.
 */
public record BeneficioConcedidoEvent(
        UUID concessaoId,
        UUID alunoId,
        String beneficioTitulo,
        String faseNome) {
}

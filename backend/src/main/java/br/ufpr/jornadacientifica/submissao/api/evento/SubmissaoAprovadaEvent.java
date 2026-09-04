package br.ufpr.jornadacientifica.submissao.api.evento;

import java.time.Instant;
import java.util.UUID;

/**
 * Publicado quando uma etapa e aprovada pela PRIMEIRA vez (reaprovacoes nao publicam
 * de novo — mesma condicao que evita conceder XP duas vezes, regra 3).
 *
 * Mora em api/evento/, nao em dominio/: quem escuta e outro modulo, e nenhum modulo
 * pode importar o dominio de outro (ver secao 5 do CLAUDE.md). O evento e um contrato
 * publico, como um DTO.
 *
 * Quem escuta e o modulo gamificacao (OuvinteDeSubmissaoAprovada), que converte a
 * aprovacao em XP. A seta aponta num sentido so: gamificacao importa este record;
 * submissao nao sabe que gamificacao existe.
 *
 * A guarda de "so na primeira aprovacao" que este publicador aplica NAO e o que
 * impede o XP em dobro — quem impede e o livro-razao do lado de quem escuta. Aqui ela
 * so evita trafego inutil.
 */
public record SubmissaoAprovadaEvent(
        UUID submissaoId, UUID jornadaId, UUID etapaId, int xpConclusaoEtapa, Instant avaliadoEm) {
}

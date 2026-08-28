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
 * Ninguem escuta este evento hoje — o credito de XP acontece sincronamente dentro de
 * JornadaFacade.registrarAvaliacao, porque xpTotal e dado do proprio modulo jornada.
 * Este evento existe como ponto de extensao para o futuro modulo gamificacao (niveis,
 * emblemas) plugar sem que submissao precise conhece-lo.
 */
public record SubmissaoAprovadaEvent(
        UUID submissaoId, UUID jornadaId, UUID etapaId, int xpConclusaoEtapa, Instant avaliadoEm) {
}

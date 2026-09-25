package br.ufpr.jornadacientifica.jornada.api;

import java.util.UUID;

/**
 * Uma etapa dentro de uma fase, na visao de trilha: so o que o card da fase no
 * dashboard mostra (nome e estado). O enunciado, as dicas e os limites ficam no
 * DetalheFaseDTO, que so e entregue para fase desbloqueada.
 *
 * estado: o mesmo EstadoProgressoEtapa que DetalheFaseDTO usa (NAO_INICIADA,
 * EM_ANDAMENTO, EM_ANALISE, APROVADA, REVISAO_NECESSARIA).
 */
public record EtapaNaTrilhaDTO(UUID id, int ordem, String nome, String estado) {
}

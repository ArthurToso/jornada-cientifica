package br.ufpr.jornadacientifica.jornada.api.evento;

import java.time.Instant;
import java.util.UUID;

/**
 * Publicado quando a aprovacao de uma etapa deixa TODAS as etapas obrigatorias da
 * fase no estado APROVADA.
 *
 * Mora em api/evento/, e nao em dominio/evento/, porque quem escuta e outro modulo
 * ({@code gamificacao}) e nenhum modulo pode importar o dominio de outro (secao 5 do
 * CLAUDE.md). Vale o mesmo raciocinio de um DTO: e contrato publico.
 *
 * PODE SER PUBLICADO MAIS DE UMA VEZ para a mesma fase. Pela regra 3, o aluno pode
 * reenviar uma etapa ja aprovada; a fase deixa de estar completa e volta a ficar
 * quando o professor aprovar de novo — e este evento sai outra vez. Nao ha aqui
 * nenhuma memoria de "ja publiquei": garantir que o XP e o emblema saem uma vez so e
 * responsabilidade de quem escuta, nao de quem publica. Quem publica nao sabe o que o
 * outro lado ja concedeu.
 *
 * faseOrdem viaja junto porque o catalogo de fases e configuravel em banco (RNF14) e
 * quem escuta nao tem — nem pode ter — chave estrangeira para jrn_fase.
 */
public record FaseConcluidaEvent(
        UUID jornadaId, UUID faseId, int faseOrdem, String faseNome, int xpConclusaoFase, Instant concluidaEm) {
}

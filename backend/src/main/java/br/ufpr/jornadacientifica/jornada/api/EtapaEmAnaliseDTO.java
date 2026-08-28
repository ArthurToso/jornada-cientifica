package br.ufpr.jornadacientifica.jornada.api;

import java.time.Instant;
import java.util.UUID;

/**
 * Uma etapa aguardando parecer do professor. Contrato consumido por {@code submissao}
 * para montar a fila de avaliacao — o estado EM_ANALISE mora em {@code jornada}, mas a
 * submissao correspondente mora em {@code submissao}, entao a fila e montada cruzando
 * os dois pela Facade.
 */
public record EtapaEmAnaliseDTO(
        UUID jornadaId, UUID alunoId, UUID etapaId, String etapaNome, String faseNome, Instant emAnaliseDesde) {
}

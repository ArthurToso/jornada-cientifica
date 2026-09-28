package br.ufpr.jornadacientifica.gamificacao.api;

import br.ufpr.jornadacientifica.arquivo.api.ArquivoDTO;

import java.time.Instant;
import java.util.UUID;

/**
 * Um beneficio como o professor o ve na tela de cadastro (RF76).
 *
 * faseId vem sem o nome da fase: a tela ja tem a lista de fases (GET
 * /api/professor/fases) e compoe as duas, como no ADR-005 secao 2. anexo e nulo quando
 * o beneficio nao tem; o metadado vem da ArquivoFacade.
 */
public record BeneficioDTO(
        UUID id,
        UUID faseId,
        String titulo,
        String descricao,
        ArquivoDTO anexo,
        boolean ativo,
        Instant criadoEm) {
}

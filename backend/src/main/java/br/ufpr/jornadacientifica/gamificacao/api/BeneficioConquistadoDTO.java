package br.ufpr.jornadacientifica.gamificacao.api;

import br.ufpr.jornadacientifica.arquivo.api.ArquivoDTO;

import java.time.Instant;
import java.util.UUID;

/**
 * Um beneficio que o aluno ganhou, na tela de Conquistas (RF77).
 *
 * utilizadoEm e nulo enquanto o beneficio esta disponivel; a JC0082 passa a preenche-lo
 * quando o professor marcar o uso. anexo e nulo quando o beneficio nao tem.
 */
public record BeneficioConquistadoDTO(
        UUID beneficioId,
        UUID faseId,
        String titulo,
        String descricao,
        ArquivoDTO anexo,
        Instant concedidoEm,
        Instant utilizadoEm) {
}

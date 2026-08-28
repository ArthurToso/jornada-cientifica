package br.ufpr.jornadacientifica.submissao.api;

import java.time.Instant;
import java.util.UUID;

/**
 * Uma submissao esperando parecer, na fila do professor.
 *
 * esperandoHaMinutos e calculado no servidor a partir de enviadaEm, para a tela nao
 * precisar fazer conta de fuso horario nem depender do relogio do navegador.
 */
public record PendenteDeAvaliacaoDTO(
        UUID submissaoId,
        UUID etapaId,
        String etapaNome,
        String faseNome,
        String alunoNome,
        int numeroVersao,
        Instant enviadaEm,
        long esperandoHaMinutos) {
}

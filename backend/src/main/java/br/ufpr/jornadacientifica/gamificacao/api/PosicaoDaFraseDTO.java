package br.ufpr.jornadacientifica.gamificacao.api;

import java.util.UUID;

/**
 * Uma posicao da frase da jornada, como o aluno a ve. RF89.
 *
 * @param conquistada o aluno ja concluiu esta fase alguma vez
 * @param texto       o trecho atual da fase; nulo se a fase nao foi conquistada (o aluno
 *                    nao ve o que ainda falta) ou se a fase nao tem trecho cadastrado
 */
public record PosicaoDaFraseDTO(UUID faseId, int faseOrdem, boolean conquistada, String texto) {
}

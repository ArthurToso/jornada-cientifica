package br.ufpr.jornadacientifica.gamificacao.api;

import java.util.UUID;

/**
 * Uma fase na tela do professor, com o trecho da frase dela. RF89.
 *
 * @param texto nulo quando a fase ainda nao tem trecho
 */
public record TrechoDaFraseDTO(UUID faseId, int faseOrdem, String faseNome, String texto) {
}

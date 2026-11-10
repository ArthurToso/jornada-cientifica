package br.ufpr.jornadacientifica.gamificacao.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Corpo do cadastro do trecho de uma fase. A fase vem na URL.
 *
 * O @Size conta o texto como chegou, com os espacos das pontas; quem decide de verdade e
 * a entidade TrechoDaFrase, que conta depois do trim. Os dois so divergem num texto com
 * espacos sobrando, e ai o 400 daqui e o comportamento esperado.
 */
public record TrechoDaFraseRequest(
        @NotBlank(message = "texto e obrigatorio")
        @Size(max = 40, message = "texto deve ter no maximo 40 caracteres")
        String texto) {
}

package br.ufpr.jornadacientifica.gamificacao.api;

import br.ufpr.jornadacientifica.gamificacao.dominio.Emblema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Corpo de PUT /api/professor/emblemas/fase/{faseOrdem}. RF90. */
public record NomeDoEmblemaRequest(
        @NotBlank(message = "o nome da medalha e obrigatorio")
        @Size(max = Emblema.TAMANHO_MAXIMO_DO_NOME, message = "o nome da medalha deve ter no maximo 150 caracteres")
        String nome) {
}

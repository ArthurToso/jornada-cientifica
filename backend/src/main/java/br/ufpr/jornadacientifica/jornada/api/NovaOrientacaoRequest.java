package br.ufpr.jornadacientifica.jornada.api;

import jakarta.validation.constraints.NotBlank;

/** Corpo do PUT que publica ou revisa o texto da orientacao. Anexos vao por outra rota. */
public record NovaOrientacaoRequest(@NotBlank(message = "texto e obrigatorio") String texto) {
}

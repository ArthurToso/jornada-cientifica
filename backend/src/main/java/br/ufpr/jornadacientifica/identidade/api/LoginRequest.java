package br.ufpr.jornadacientifica.identidade.api;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "email institucional e obrigatorio")
        @Email(message = "email institucional invalido")
        String email,
        @NotBlank(message = "senha e obrigatoria") String senha) {
}

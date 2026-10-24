package br.ufpr.jornadacientifica.identidade.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PerfilAcademicoRequest(
        @NotBlank(message = "curso e obrigatorio") @Size(max = 150, message = "curso deve ter no maximo 150 caracteres") String curso) {
}

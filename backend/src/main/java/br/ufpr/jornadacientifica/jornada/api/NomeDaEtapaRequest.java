package br.ufpr.jornadacientifica.jornada.api;

import br.ufpr.jornadacientifica.jornada.dominio.NomeDoCatalogo;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

/** O nome novo de uma etapa, dentro de {@link NomesDaFaseRequest}. RF90. */
public record NomeDaEtapaRequest(
        @NotNull(message = "etapaId e obrigatorio")
        UUID etapaId,
        @NotBlank(message = "o nome da etapa e obrigatorio")
        @Size(max = NomeDoCatalogo.TAMANHO_MAXIMO, message = "o nome da etapa deve ter no maximo 150 caracteres")
        String nome) {
}

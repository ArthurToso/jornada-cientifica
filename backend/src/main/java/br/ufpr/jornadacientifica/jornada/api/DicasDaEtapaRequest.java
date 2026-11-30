package br.ufpr.jornadacientifica.jornada.api;

import br.ufpr.jornadacientifica.jornada.dominio.Etapa;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

/**
 * As dicas novas de uma etapa, dentro de {@link DicasDaFaseRequest}. JC0134.
 *
 * dicas pode vir nula ou em branco: e assim que o professor deixa a etapa sem dicas.
 * Por isso nao ha @NotBlank aqui, so o limite de tamanho.
 */
public record DicasDaEtapaRequest(
        @NotNull(message = "etapaId e obrigatorio")
        UUID etapaId,
        @Size(max = Etapa.TAMANHO_MAXIMO_DAS_DICAS, message = "as dicas devem ter no maximo 2000 caracteres")
        String dicas) {
}

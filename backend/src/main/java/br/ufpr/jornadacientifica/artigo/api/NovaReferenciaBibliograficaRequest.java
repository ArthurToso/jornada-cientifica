package br.ufpr.jornadacientifica.artigo.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record NovaReferenciaBibliograficaRequest(
        @NotBlank @Size(max = 300) String titulo,
        @NotBlank @Size(max = 500) String autores,
        Integer ano,
        @Size(max = 300) String veiculo,
        @Size(max = 200) String doi,
        UUID arquivoId,
        TipoReferencia tipo,
        @Size(max = 2048) String url) {
}

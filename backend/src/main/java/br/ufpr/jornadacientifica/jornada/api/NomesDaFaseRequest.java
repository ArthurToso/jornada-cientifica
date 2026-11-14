package br.ufpr.jornadacientifica.jornada.api;

import br.ufpr.jornadacientifica.jornada.dominio.NomeDoCatalogo;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Corpo de PUT /api/professor/fases/{faseId}/nomes. RF90.
 *
 * O @Valid na lista faz o Bean Validation descer em cada item: sem ele, um nome de
 * etapa em branco passaria por aqui e so seria barrado no dominio, como erro 500.
 */
public record NomesDaFaseRequest(
        @NotBlank(message = "o nome da fase e obrigatorio")
        @Size(max = NomeDoCatalogo.TAMANHO_MAXIMO, message = "o nome da fase deve ter no maximo 150 caracteres")
        String nome,
        @NotNull(message = "a lista de etapas e obrigatoria (pode ser vazia)")
        List<@Valid NomeDaEtapaRequest> etapas) {
}

package br.ufpr.jornadacientifica.submissao.api;

import jakarta.validation.constraints.NotEmpty;

import java.util.List;
import java.util.UUID;

/**
 * Ids dos arquivos que o aluno ja subiu, na ordem em que devem aparecer.
 *
 * A quantidade minima NAO e validada aqui por anotacao: ela vem da configuracao da
 * etapa em banco (a Fase 2 pede de 3 a 5, mas os numeros sao configuraveis — RNF14), entao a
 * checagem mora no SubmissaoService, que conhece a Etapa. Aqui so garantimos que veio
 * alguma coisa. Mesmo criterio de NovaSubmissaoRequest.
 */
public record NovaSubmissaoDeArquivosRequest(
        @NotEmpty(message = "arquivoIds e obrigatorio") List<UUID> arquivoIds) {
}

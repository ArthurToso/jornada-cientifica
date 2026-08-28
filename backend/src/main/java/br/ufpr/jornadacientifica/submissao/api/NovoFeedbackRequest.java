package br.ufpr.jornadacientifica.submissao.api;

import jakarta.validation.constraints.NotNull;

/**
 * decisao: APROVADO ou REVISAO_NECESSARIA.
 *
 * comentario nao tem @NotBlank porque a obrigatoriedade depende da decisao: e
 * obrigatorio quando o professor pede revisao (o aluno precisa saber o que corrigir) e
 * opcional numa aprovacao. Regra condicional nao cabe em anotacao de campo, entao a
 * checagem mora no AvaliacaoService.
 */
public record NovoFeedbackRequest(
        @NotNull(message = "decisao e obrigatoria") DecisaoRequest decisao, String comentario) {

    /** Espelha submissao.dominio.Decisao, mas como tipo de entrada da API. */
    public enum DecisaoRequest {
        APROVADO,
        REVISAO_NECESSARIA
    }
}

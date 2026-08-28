package br.ufpr.jornadacientifica.submissao.api;

import jakarta.validation.constraints.NotBlank;

/**
 * O tamanho minimo/maximo NAO e validado aqui por anotacao: ele vem da configuracao da
 * etapa em banco (RF21), entao a checagem mora no SubmissaoService, que conhece a
 * Etapa. Aqui so garantimos que veio algum conteudo.
 */
public record NovaSubmissaoRequest(@NotBlank(message = "conteudo e obrigatorio") String conteudo) {
}

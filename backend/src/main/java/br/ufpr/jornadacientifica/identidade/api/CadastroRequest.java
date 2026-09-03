package br.ufpr.jornadacientifica.identidade.api;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Corpo do cadastro publico de aluno.
 *
 * A confirmacao de senha que aparece no prototipo nao entra neste record de proposito:
 * ela existe para o usuario perceber um erro de digitacao, e quem conhece os dois campos
 * digitados e a tela. O servidor recebe uma senha so.
 *
 * O papel tambem nao vem na requisicao: cadastro publico cria ALUNO, sempre. Conta de
 * professor continua nascendo por carga administrativa — quem avalia nao pode ser
 * escolhido por quem preenche o formulario.
 */
public record CadastroRequest(
        @NotBlank(message = "nome completo e obrigatorio")
        @Size(max = 150, message = "nome completo deve ter no maximo 150 caracteres")
        String nomeCompleto,

        @NotBlank(message = "email institucional e obrigatorio")
        @Email(message = "email institucional invalido")
        @Size(max = 150, message = "email institucional deve ter no maximo 150 caracteres")
        String email,

        // Limite superior de 72 por causa do BCrypt: ele ignora tudo o que passa de 72
        // bytes, entao uma senha maior seria cadastrada e, depois, qualquer texto com o
        // mesmo prefixo de 72 bytes tambem passaria no login. Barramos antes de chegar la.
        @NotBlank(message = "senha e obrigatoria")
        @Size(min = 8, max = 72, message = "senha deve ter entre 8 e 72 caracteres")
        String senha) {
}

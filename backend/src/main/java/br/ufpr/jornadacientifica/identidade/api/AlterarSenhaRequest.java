package br.ufpr.jornadacientifica.identidade.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Corpo da troca de senha do usuario autenticado. RF59.
 *
 * Nao ha campo de usuario: a conta alterada e sempre a do token. Se o id viesse no
 * corpo, existiria um caminho para trocar a senha de outra pessoa, e a unica coisa
 * segurando isso seria lembrar de conferir — aqui nao ha o que conferir.
 *
 * A confirmacao da nova senha tambem nao entra, pelo mesmo motivo ja escrito em
 * CadastroRequest: ela existe para o usuario perceber um erro de digitacao, e quem
 * conhece os dois campos digitados e a tela.
 */
public record AlterarSenhaRequest(
        @NotBlank(message = "senha atual e obrigatoria")
        String senhaAtual,

        // Mesmo limite do cadastro, pelo mesmo motivo: o BCrypt ignora o que passa de
        // 72 bytes, entao uma senha maior seria gravada e, depois, qualquer texto com o
        // mesmo prefixo de 72 bytes tambem entraria.
        @NotBlank(message = "nova senha e obrigatoria")
        @Size(min = 8, max = 72, message = "nova senha deve ter entre 8 e 72 caracteres")
        String novaSenha) {
}

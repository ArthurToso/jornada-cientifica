package br.ufpr.jornadacientifica.identidade.dominio;

import br.ufpr.jornadacientifica.comum.excecao.RequisicaoInvalidaException;

/**
 * A senha atual informada na troca de senha nao confere (RF59).
 *
 * E 400, e nao 401 como o login, de proposito. Quem chama este caminho ja esta
 * autenticado — o servidor sabe exatamente quem e. O que nao serve e o corpo da
 * requisicao, que e a definicao de RequisicaoInvalidaException.
 *
 * A escolha tambem tem consequencia visivel na tela: o erroHttpInterceptor do frontend
 * derruba a sessao em qualquer 401 que nao venha de /auth/login. Com 401 aqui, errar a
 * senha atual expulsaria o usuario para o login dizendo que a sessao expirou.
 */
public class SenhaAtualIncorretaException extends RequisicaoInvalidaException {

    public SenhaAtualIncorretaException() {
        super("A senha atual informada nao confere.");
    }
}

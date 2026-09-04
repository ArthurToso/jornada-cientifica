package br.ufpr.jornadacientifica.gamificacao.dominio;

/**
 * O que aconteceu com o nivel do aluno depois de um credito de XP. Quando
 * {@code de == para} nao houve subida e nao ha notificacao a criar.
 */
public record SubidaDeNivel(int de, int para) {

    public boolean houveSubida() {
        return para > de;
    }
}

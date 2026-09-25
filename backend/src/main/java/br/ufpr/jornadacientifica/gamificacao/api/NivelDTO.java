package br.ufpr.jornadacientifica.gamificacao.api;

/**
 * Um degrau da escada de niveis, para a tela de conquistas desenhar a escada inteira.
 * RF06, RF08. Os limiares vem de gam_nivel: mudar o banco muda a escada na tela.
 */
public record NivelDTO(int numero, String nome, int xpMinimo) {
}

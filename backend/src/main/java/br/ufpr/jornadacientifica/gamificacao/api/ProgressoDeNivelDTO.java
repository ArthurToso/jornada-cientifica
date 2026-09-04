package br.ufpr.jornadacientifica.gamificacao.api;

/**
 * Onde o aluno esta na escada de niveis e quanto falta para o proximo degrau. RF06.
 *
 * Os campos com sufixo "doProximo" sao nulos quando o aluno chegou ao ultimo nivel —
 * a tela usa essa ausencia para desenhar a barra cheia em vez de inventar um degrau
 * que nao existe. O percentual e calculado no servidor de proposito: e a mesma conta
 * que a barra desenha, e ter duas versoes dela (uma aqui, outra no Angular) e o tipo
 * de duplicacao que sai do lugar sem ninguem perceber.
 */
public record ProgressoDeNivelDTO(
        int numero,
        String nome,
        int xpMinimoDoNivelAtual,
        Integer xpMinimoDoProximoNivel,
        String nomeDoProximoNivel,
        int xpFaltandoParaOProximo,
        int percentualParaOProximo) {
}

/**
 * Liga ou desliga a missao interativa (RPG Paper Maker) em todas as fases. JC0128.
 *
 * Desligada, a fase comeca direto pela producao: o stepper fica com dois passos
 * (producao e feedback), o botao da introducao leva a tela de producao e a rota da
 * missao devolve o aluno para a introducao. Ligada, volta o passo "Jogar Missao".
 *
 * Vem desligada porque o jogo nao ficou pronto para a entrega (JC0036, JC0072) e a
 * tela da missao hoje e so um placeholder. Quando o jogo existir, troque para true:
 * e o unico lugar que muda. O backend nao sabe da missao, entao nada muda nele.
 *
 * Fica no codigo, e nao no banco, porque vale para a plataforma inteira e nao para
 * uma fase ou turma; um ambiente do Angular (environments + fileReplacements) faria
 * o mesmo com mais configuracao para um valor que nao muda entre maquinas.
 */
export const MISSAO_HABILITADA = false;

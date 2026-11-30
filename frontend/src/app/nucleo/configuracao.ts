/**
 * Liga ou desliga a missao de todas as fases: o trecho do video narrativo da fase
 * (ADR-017). JC0128, JC0131.
 *
 * Desligada, a fase comeca direto pela producao: o stepper fica com dois passos
 * (producao e feedback), o botao da introducao leva a tela de producao e a rota da
 * missao devolve o aluno para a introducao. Ligada, volta o passo "Assistir à missão".
 *
 * Ficou desligada ate os arquivos de video entrarem em frontend/public/videos, e foi
 * ligada na JC0132. Para tirar a missao de novo, troque para false: e o unico lugar
 * que muda. O backend nao sabe da missao, entao nada muda nele.
 *
 * Fica no codigo, e nao no banco, porque vale para a plataforma inteira e nao para
 * uma fase ou turma; um ambiente do Angular (environments + fileReplacements) faria
 * o mesmo com mais configuracao para um valor que nao muda entre maquinas.
 */
export const MISSAO_HABILITADA = true;

import { Conquistas, EmblemaConquista } from '../../nucleo/modelos';

/**
 * A imagem da medalha de uma fase, em frontend/public.
 *
 * O arquivo segue a convencao medalha-fase{ordem}.png, uma por fase. A imagem nao mora
 * no banco porque e arte da interface, nao conteudo pedagogico: o que e configuravel
 * (nome e descricao do emblema) vem da gamificacao, por emblemaDaFase abaixo. Antes
 * desta funcao as telas fixavam medalha-fase1.png, e a Fase 2 mostrava a medalha da 1.
 */
export function imagemDaMedalha(ordemDaFase: number): string {
  return `medalha-fase${ordemDaFase}.png`;
}

/**
 * O emblema que a fase de tal ordem concede, como veio de GET /gamificacao/conquistas.
 * Null enquanto as conquistas nao carregaram — a tela tem de se virar sem o nome.
 *
 * A ligacao e pela ORDEM da fase (criterio_fase_ordem em gam_emblema), e nao pelo id:
 * gamificacao nao conhece as fases do modulo jornada (ADR-005), so o numero delas.
 */
export function emblemaDaFase(conquistas: Conquistas | null, ordemDaFase: number): EmblemaConquista | null {
  if (conquistas === null) {
    return null;
  }
  const emblema = conquistas.emblemas.find((candidato) => candidato.faseOrdem === ordemDaFase);
  return emblema ?? null;
}

/** Texto alternativo da medalha: o nome do emblema quando ja se sabe, senao o numero da fase. */
export function descricaoDaMedalha(emblema: EmblemaConquista | null, ordemDaFase: number): string {
  if (emblema === null) {
    return `Emblema da Fase ${ordemDaFase}`;
  }
  return `Emblema ${emblema.nome}`;
}

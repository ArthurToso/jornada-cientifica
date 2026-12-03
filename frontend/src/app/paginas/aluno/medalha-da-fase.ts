import { Conquistas, EmblemaConquista } from '../../nucleo/modelos';

/**
 * A imagem da medalha de uma fase, em frontend/public.
 *
 * O arquivo segue a convencao medalha-fase{ordem}.svg, uma por fase. A imagem nao mora
 * no banco porque e arte da interface, nao conteudo pedagogico: o que e configuravel
 * (nome e descricao do emblema) vem da gamificacao, por emblemaDaFase abaixo. Antes
 * desta funcao as telas fixavam medalha-fase1.png, e a Fase 2 mostrava a medalha da 1.
 *
 * Desde a JC0135 a arte e a "constelacao em orbita" (proposta B2), com o nome da medalha
 * desenhado na placa. O nome e fixo no arquivo, por decisao do autor: se o professor
 * renomear a medalha (RF90), o texto de emblemaDaFase muda, mas a imagem nao. As letras
 * estao em contorno (path), e nao em <text>: um SVG aberto por <img> nao enxerga a
 * Nunito que a pagina baixa, e cairia na fonte que a maquina tiver instalada.
 */
export function imagemDaMedalha(ordemDaFase: number): string {
  return `medalha-fase${ordemDaFase}.svg`;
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

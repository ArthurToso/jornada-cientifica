/** Os tres arquivos do trecho do video narrativo de uma fase, em frontend/public/videos. */
export interface VideoDaMissao {
  video: string;
  legenda: string;
  capa: string;
}

/**
 * O trecho do video narrativo que abre a fase (ADR-017, RF91).
 *
 * Os arquivos seguem a convencao missao-fase{ordem}, como as medalhas
 * (medalha-da-fase.ts): o video (.mp4), a legenda em portugues (.vtt) e a capa (.png),
 * que e o primeiro quadro do trecho. Nao moram no banco porque sao midia produzida uma
 * vez, fora do sistema (video-tcc/); o ADR-017 registra essa excecao ao RNF14.
 *
 * O caminho e relativo, sem barra no comeco, pelo mesmo motivo das medalhas: o Angular
 * resolve a partir do <base href>, entao funciona tambem se o sistema for publicado
 * numa subpasta do servidor.
 */
export function videoDaMissao(ordemDaFase: number): VideoDaMissao {
  const base = `videos/missao-fase-${ordemDaFase}`;
  return {
    video: `${base}.mp4`,
    legenda: `${base}.vtt`,
    capa: `${base}.png`,
  };
}

/** Os arquivos do trecho do video narrativo de uma fase, em frontend/public/videos. */
export interface VideoDaMissao {
  video: string;
  capa: string;
  /** O ultimo trecho (batalha contra Artigon e volta a Terra): o monitor fica roxo. */
  final: boolean;
}

/**
 * Quantos trechos o video narrativo tem: um por fase, de missao-fase-1 a missao-fase-5.
 * Fica no codigo pelo mesmo motivo dos arquivos (ADR-017): e midia produzida uma vez,
 * fora do sistema, e trocar um trecho ja exige publicar o frontend de novo.
 */
export const QUANTIDADE_DE_TRECHOS = 5;

/**
 * O trecho do video narrativo que abre a fase (ADR-017, RF91).
 *
 * Os arquivos seguem a convencao missao-fase-{ordem}, como as medalhas
 * (medalha-da-fase.ts): o video (.mp4) e a capa (.jpg), que e o primeiro quadro do
 * trecho. Nao ha arquivo de legenda: a legenda ja esta gravada na imagem do video
 * (JC0132). Nao moram no banco porque sao midia produzida uma vez, fora do sistema
 * (video-tcc/); o ADR-017 registra essa excecao ao RNF14.
 *
 * O caminho e relativo, sem barra no comeco, pelo mesmo motivo das medalhas: o Angular
 * resolve a partir do <base href>, entao funciona tambem se o sistema for publicado
 * numa subpasta do servidor.
 */
export function videoDaMissao(ordemDaFase: number): VideoDaMissao {
  const base = `videos/missao-fase-${ordemDaFase}`;
  return {
    video: `${base}.mp4`,
    capa: `${base}.jpg`,
    final: ordemDaFase === QUANTIDADE_DE_TRECHOS,
  };
}

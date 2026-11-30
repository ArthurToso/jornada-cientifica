/**
 * Escreve uma quantidade de segundos do video como "m:ss" (0:07, 0:35, 1:10), o
 * formato dos players de video. Arredonda para baixo: o contador so muda quando o
 * segundo inteiro passou.
 *
 * Antes de o navegador ler a duracao do arquivo, o <video> informa NaN; e, num
 * arquivo de transmissao ao vivo, Infinity. Nos dois casos vale 0:00, para a tela
 * nunca mostrar "NaN:NaN".
 */
export function formatarTempoDoVideo(segundos: number): string {
  if (!Number.isFinite(segundos) || segundos < 0) {
    return '0:00';
  }
  const inteiros = Math.floor(segundos);
  const minutos = Math.floor(inteiros / 60);
  const resto = inteiros % 60;
  const restoComDoisDigitos = String(resto).padStart(2, '0');
  return `${minutos}:${restoComDoisDigitos}`;
}

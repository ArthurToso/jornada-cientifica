/**
 * Quantas palavras tem o texto (RF63). Palavra e cada trecho entre espacos, tabs ou
 * quebras de linha: "artigo-cientifico" conta uma, "artigo cientifico" conta duas.
 *
 * E a mesma regra de ConteudoDaPostagem.contarPalavras no backend. O \s do JavaScript ja
 * reconhece os espacos especiais do Unicode (como o espaco nao separavel); no Java isso
 * pede a flag UNICODE_CHARACTER_CLASS, que o backend usa. Se as duas contas
 * discordassem, a tela liberaria o botao e o servidor recusaria a postagem.
 *
 * So os pedacos nao vazios contam: o split devolve um pedaco vazio quando o texto comeca
 * ou termina com espaco.
 */
export function contarPalavras(texto: string): number {
  let palavras = 0;
  for (const pedaco of texto.split(/\s+/)) {
    if (pedaco !== '') {
      palavras++;
    }
  }
  return palavras;
}

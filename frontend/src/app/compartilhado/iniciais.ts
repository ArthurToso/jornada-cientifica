/**
 * Iniciais para um avatar: primeira e ultima palavra do nome ("Ana Beatriz Souza" ->
 * "AS"). Nome de uma palavra so da uma letra; nome vazio da vazio. Usada no card de
 * perfil do menu e nos avatares da conversa do historico.
 */
export function iniciaisDoNome(nome: string): string {
  const palavras: string[] = [];
  for (const parte of nome.trim().split(' ')) {
    if (parte !== '') {
      palavras.push(parte);
    }
  }
  if (palavras.length === 0) {
    return '';
  }
  const primeira = palavras[0].charAt(0);
  if (palavras.length === 1) {
    return primeira.toUpperCase();
  }
  const ultima = palavras[palavras.length - 1].charAt(0);
  return (primeira + ultima).toUpperCase();
}

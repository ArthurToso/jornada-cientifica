import { HttpErrorResponse } from '@angular/common/http';

/**
 * Entrega ao navegador um arquivo baixado pelo HttpClient.
 *
 * Nao da para usar <a href="/api/..." download>: os endpoints exigem o header
 * Authorization, e navegacao normal do navegador nao passa header nenhum. Entao a tela
 * baixa o conteudo como Blob pelo HttpClient (ai o interceptor injeta o token), vira
 * esse Blob numa URL temporaria de memoria e clica nela.
 */
export function dispararDownload(conteudo: Blob, nomeSugerido: string): void {
  const url = URL.createObjectURL(conteudo);
  const link = document.createElement('a');
  link.href = url;
  link.download = nomeSugerido;
  link.click();
  // Sem o revoke o Blob fica preso na memoria da aba ate o F5.
  URL.revokeObjectURL(url);
}

/**
 * O nome que o servidor manda em `Content-Disposition: attachment; filename="x.zip"`.
 * O cabecalho so e legivel porque o CorsConfig o expoe; sem ele, usa o padrao.
 */
export function nomeDoContentDisposition(cabecalho: string | null, padrao: string): string {
  if (cabecalho === null) {
    return padrao;
  }
  const encontrado = /filename="?([^";]+)"?/.exec(cabecalho);
  if (encontrado === null) {
    return padrao;
  }
  return encontrado[1];
}

/**
 * O `detail` do ProblemDetail de um pedido feito com `responseType: 'blob'`.
 *
 * Armadilha: com responseType 'blob', o HttpClient entrega o corpo do ERRO tambem como
 * Blob, nao como JSON. O `erro.error.detail` que as outras telas leem viria undefined —
 * e preciso ler o texto do Blob e converter.
 */
export async function detalheDoErroEmBlob(erro: unknown, padrao: string): Promise<string> {
  if (!(erro instanceof HttpErrorResponse) || !(erro.error instanceof Blob)) {
    return padrao;
  }
  try {
    const corpo = JSON.parse(await erro.error.text()) as { detail?: unknown };
    if (typeof corpo.detail === 'string') {
      return corpo.detail;
    }
  } catch {
    // Corpo que nao e JSON (erro de rede, proxy): fica a mensagem padrao.
  }
  return padrao;
}

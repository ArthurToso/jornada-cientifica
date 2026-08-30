import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';

import { API_BASE } from './api';

/**
 * Download do anexo da orientacao.
 *
 * Nao da para usar <a href="/api/arquivos/{id}" download>: o endpoint exige o
 * header Authorization, e navegacao normal do navegador nao passa header nenhum.
 * Entao baixamos o conteudo como Blob pelo HttpClient (ai o interceptor injeta o
 * token), viramos esse Blob numa URL temporaria de memoria e clicamos nela.
 */
@Injectable({ providedIn: 'root' })
export class ArquivoService {
  constructor(private readonly http: HttpClient) {}

  baixar(arquivoId: string, nomeSugerido: string): Observable<Blob> {
    return this.http
      .get(`${API_BASE}/arquivos/${arquivoId}`, { responseType: 'blob' })
      .pipe(tap((conteudo) => dispararDownload(conteudo, nomeSugerido)));
  }
}

function dispararDownload(conteudo: Blob, nomeSugerido: string): void {
  const url = URL.createObjectURL(conteudo);
  const link = document.createElement('a');
  link.href = url;
  link.download = nomeSugerido;
  link.click();
  // Sem o revoke o Blob fica preso na memoria da aba ate o F5.
  URL.revokeObjectURL(url);
}

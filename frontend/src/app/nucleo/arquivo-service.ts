import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';

import { API_BASE } from './api';
import { dispararDownload } from './download';

/**
 * Download do anexo da orientacao. Por que passa pelo HttpClient, e nao por um link
 * direto: ver dispararDownload.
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

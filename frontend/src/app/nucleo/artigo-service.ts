import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { API_BASE } from './api';
import { ArtigoPreview } from './modelos';

@Injectable({ providedIn: 'root' })
export class ArtigoService {
  private readonly http = inject(HttpClient);

  preview(fase: number) {
    return this.http.get<ArtigoPreview>(`${API_BASE}/artigo/preview?fase=${fase}`);
  }

  figura(arquivoId: string) {
    return this.http.get(`${API_BASE}/arquivos/${arquivoId}`, { responseType: 'blob' });
  }
}

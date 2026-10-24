import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { API_BASE } from './api';
import { ArtigoPreview, EdicaoFinal, ReferenciaBibliografica } from './modelos';

@Injectable({ providedIn: 'root' })
export class ArtigoService {
  private readonly http = inject(HttpClient);

  preview(fase: number) {
    return this.http.get<ArtigoPreview>(`${API_BASE}/artigo/preview?fase=${fase}`);
  }

  /** O rascunho da edicao final, uma secao por etapa de origem. RF86. */
  edicaoFinal() {
    return this.http.get<EdicaoFinal>(`${API_BASE}/artigo/edicao-final`);
  }

  figura(arquivoId: string) {
    return this.http.get(`${API_BASE}/arquivos/${arquivoId}`, { responseType: 'blob' });
  }

  referencias() {
    return this.http.get<ReferenciaBibliografica[]>(`${API_BASE}/artigo/referencias`);
  }

  cadastrarReferencia(dados: {
    titulo: string; autores: string; ano: number | null; veiculo: string | null;
    doi: string | null; tipo: ReferenciaBibliografica['tipo']; url: string | null;
  }) {
    return this.http.post<ReferenciaBibliografica>(`${API_BASE}/artigo/referencias`, dados);
  }
}

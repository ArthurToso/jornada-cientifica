import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { API_BASE } from './api';
import { Figura } from './modelos';

@Injectable({ providedIn: 'root' })
export class FiguraService {
  private readonly http = inject(HttpClient);

  cadastrar(etapaId: string, arquivo: File, legenda: string, fonte: string): Observable<Figura> {
    const formulario = new FormData();
    formulario.append('arquivo', arquivo);
    formulario.append('legenda', legenda);
    if (fonte.trim().length > 0) {
      formulario.append('fonte', fonte.trim());
    }
    return this.http.post<Figura>(`${API_BASE}/artigo/etapas/${etapaId}/figuras`, formulario);
  }
}

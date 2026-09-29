import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { API_BASE } from './api';

@Injectable({ providedIn: 'root' })
export class ArtigoService {
  private readonly http = inject(HttpClient);

  preview(fase: number) {
    return this.http.get(`${API_BASE}/artigo/preview?fase=${fase}`, { responseType: 'blob' });
  }
}

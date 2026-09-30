import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { API_BASE } from './api';
import { EstatisticasBiblioteca, MaterialBiblioteca, OpcoesBiblioteca } from './modelos';

@Injectable({ providedIn: 'root' })
export class BibliotecaService {
  private readonly base = `${API_BASE}/biblioteca`;

  constructor(private readonly http: HttpClient) {}

  opcoes(): Observable<OpcoesBiblioteca> {
    return this.http.get<OpcoesBiblioteca>(`${this.base}/opcoes`);
  }

  buscar(termo: string, faseId: string, categoria: string): Observable<MaterialBiblioteca[]> {
    let params = new HttpParams();
    if (termo.trim()) params = params.set('termo', termo.trim());
    if (faseId) params = params.set('faseId', faseId);
    if (categoria) params = params.set('categoria', categoria);
    return this.http.get<MaterialBiblioteca[]>(`${this.base}/materiais`, { params });
  }

  recomendados(): Observable<MaterialBiblioteca[]> {
    return this.http.get<MaterialBiblioteca[]>(`${this.base}/materiais/recomendados`);
  }

  meusMateriais(): Observable<MaterialBiblioteca[]> {
    return this.http.get<MaterialBiblioteca[]>(`${this.base}/meus-materiais`);
  }

  estatisticas(): Observable<EstatisticasBiblioteca> {
    return this.http.get<EstatisticasBiblioteca>(`${this.base}/estatisticas`);
  }

  publicar(arquivo: File, titulo: string, descricao: string, faseId: string, categoria: string): Observable<MaterialBiblioteca> {
    const corpo = new FormData();
    corpo.append('arquivo', arquivo, arquivo.name);
    corpo.append('titulo', titulo);
    corpo.append('descricao', descricao);
    if (faseId) corpo.append('faseId', faseId);
    if (categoria.trim()) corpo.append('categoria', categoria.trim());
    return this.http.post<MaterialBiblioteca>(`${this.base}/materiais`, corpo);
  }

  editar(id: string, titulo: string, descricao: string, faseId: string, categoria: string): Observable<MaterialBiblioteca> {
    return this.http.put<MaterialBiblioteca>(`${this.base}/materiais/${id}`, {
      titulo, descricao, faseId: faseId || null, categoria: categoria.trim() || null,
    });
  }

  alterarVisibilidade(id: string, visivel: boolean): Observable<MaterialBiblioteca> {
    return this.http.put<MaterialBiblioteca>(`${this.base}/materiais/${id}/visibilidade`, { visivel });
  }

  substituirArquivo(id: string, arquivo: File): Observable<void> {
    const corpo = new FormData();
    corpo.append('arquivo', arquivo, arquivo.name);
    return this.http.put<void>(`${this.base}/materiais/${id}/arquivo`, corpo);
  }

  remover(id: string): Observable<void> {
    return this.http.delete<void>(`${this.base}/materiais/${id}`);
  }

  baixar(id: string): Observable<Blob> {
    return this.http.get(`${this.base}/materiais/${id}/download`, { responseType: 'blob' });
  }

  reproduzir(id: string): Observable<Blob> {
    return this.http.get(`${this.base}/materiais/${id}/reproducao`, { responseType: 'blob' });
  }
}

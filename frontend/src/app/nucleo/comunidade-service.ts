import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { API_BASE } from './api';
import { FaseResumo, NovaPostagem, Postagem, PostagemResumo } from './modelos';

/**
 * Forum da Comunidade (JC0058). As mesmas rotas servem aluno e professor: o forum e um
 * so, e quem decide o que cada papel pode fazer e o backend.
 */
@Injectable({ providedIn: 'root' })
export class ComunidadeService {
  private readonly base = `${API_BASE}/comunidade`;

  constructor(private readonly http: HttpClient) {}

  /** Mais recente primeiro; a ordem vem pronta do servidor. RF43 */
  listar(): Observable<PostagemResumo[]> {
    return this.http.get<PostagemResumo[]>(`${this.base}/postagens`);
  }

  /** RF44 */
  obter(postagemId: string): Observable<Postagem> {
    return this.http.get<Postagem>(`${this.base}/postagens/${postagemId}`);
  }

  /** RF42 */
  publicar(postagem: NovaPostagem): Observable<Postagem> {
    return this.http.post<Postagem>(`${this.base}/postagens`, postagem);
  }

  /** As fases do seletor "fase relacionada". */
  fases(): Observable<FaseResumo[]> {
    return this.http.get<FaseResumo[]>(`${this.base}/fases`);
  }
}

import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { API_BASE } from './api';
import { ComentarioDaPostagem, FaseResumo, NovaPostagem, Postagem, PostagemResumo } from './modelos';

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

  /** Do mais antigo para o mais recente; a ordem vem pronta do servidor. RF45, RF65 */
  comentarios(postagemId: string): Observable<ComentarioDaPostagem[]> {
    return this.http.get<ComentarioDaPostagem[]>(`${this.base}/postagens/${postagemId}/comentarios`);
  }

  /** RF45, RF64 */
  comentar(postagemId: string, conteudo: string): Observable<ComentarioDaPostagem> {
    return this.http.post<ComentarioDaPostagem>(`${this.base}/postagens/${postagemId}/comentarios`, { conteudo });
  }

  /** Fixa (true) ou desafixa (false) a postagem no topo do forum. So professor. RF61 */
  definirFixacao(postagemId: string, fixada: boolean): Observable<Postagem> {
    return this.http.put<Postagem>(`${this.base}/postagens/${postagemId}/fixacao`, { fixada });
  }

  /** Exclui a postagem e os comentarios dela. RF46, RF47 */
  excluirPostagem(postagemId: string): Observable<void> {
    return this.http.delete<void>(`${this.base}/postagens/${postagemId}`);
  }

  /** RF46, RF47 */
  excluirComentario(comentarioId: string): Observable<void> {
    return this.http.delete<void>(`${this.base}/comentarios/${comentarioId}`);
  }

  /** As fases do seletor "fase relacionada". */
  fases(): Observable<FaseResumo[]> {
    return this.http.get<FaseResumo[]>(`${this.base}/fases`);
  }
}

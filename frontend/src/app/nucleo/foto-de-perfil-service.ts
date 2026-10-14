import { HttpClient } from '@angular/common/http';
import { Injectable, Signal, WritableSignal, signal } from '@angular/core';
import { Observable, tap } from 'rxjs';

import { API_BASE } from './api';

/**
 * Fotos de perfil (JC0064, RF58, ADR-013).
 *
 * <p><b>Por que blob, e nao {@code <img src="/api/...">}.</b> A rota exige o cabecalho
 * Authorization, e o navegador nao manda cabecalho nenhum ao carregar um {@code <img>}.
 * Entao a foto vem pelo HttpClient (o interceptor poe o token), como Blob, e vira uma
 * URL de memoria (blob:...) que o {@code <img>} consegue mostrar.
 *
 * <p><b>Cache por usuario, inclusive de quem nao tem foto.</b> Uma lista de comentarios
 * pode ter o mesmo autor dez vezes; sem cache seriam dez downloads. E quem nao tem foto
 * responde 404: guardar esse "nao tem" evita repetir o pedido a cada avatar. O cache vive
 * enquanto a aba estiver aberta; a foto de OUTRA pessoa trocada nesse meio tempo so
 * aparece ao recarregar a pagina. A propria foto atualiza na hora (trocar e remover
 * mexem no cache).
 */
@Injectable({ providedIn: 'root' })
export class FotoDePerfilService {
  private readonly base = `${API_BASE}/arquivos/fotos-de-perfil`;

  /**
   * Uma entrada por usuario: {@code undefined} enquanto carrega, {@code null} sem foto,
   * ou a URL blob: da foto. Signal para cada avatar redesenhar sozinho quando chegar.
   */
  private readonly fotos = new Map<string, WritableSignal<string | null | undefined>>();

  constructor(private readonly http: HttpClient) {}

  /** A foto do usuario, pedindo ao servidor so na primeira vez. */
  foto(usuarioId: string): Signal<string | null | undefined> {
    const existente = this.fotos.get(usuarioId);
    if (existente !== undefined) {
      return existente;
    }
    const nova = signal<string | null | undefined>(undefined);
    this.fotos.set(usuarioId, nova);
    this.http.get(`${this.base}/${usuarioId}`, { responseType: 'blob' }).subscribe({
      next: (conteudo) => nova.set(URL.createObjectURL(conteudo)),
      // 404 (sem foto) ou qualquer falha: mostra as iniciais. Avatar nao e motivo de erro.
      error: () => nova.set(null),
    });
    return nova;
  }

  /** Envia ou troca a propria foto; o avatar de quem esta logado atualiza na hora. RF58 */
  trocar(usuarioId: string, arquivo: File): Observable<void> {
    const corpo = new FormData();
    corpo.append('foto', arquivo, arquivo.name);
    return this.http.put<void>(`${this.base}/eu`, corpo).pipe(
      tap(() => this.definirLocal(usuarioId, URL.createObjectURL(arquivo))),
    );
  }

  /** Remove a propria foto; volta as iniciais. RF58 */
  remover(usuarioId: string): Observable<void> {
    return this.http.delete<void>(`${this.base}/eu`).pipe(tap(() => this.definirLocal(usuarioId, null)));
  }

  /**
   * Troca a entrada do cache e libera a URL antiga da memoria: cada URL blob: segura o
   * conteudo da imagem ate alguem chamar revokeObjectURL.
   */
  private definirLocal(usuarioId: string, url: string | null): void {
    const entrada = this.fotos.get(usuarioId);
    if (entrada === undefined) {
      this.fotos.set(usuarioId, signal(url));
      return;
    }
    const anterior = entrada();
    if (typeof anterior === 'string') {
      URL.revokeObjectURL(anterior);
    }
    entrada.set(url);
  }
}

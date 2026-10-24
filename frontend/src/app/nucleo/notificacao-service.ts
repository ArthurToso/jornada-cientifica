import { Injectable, inject, signal } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable, map, tap } from 'rxjs';

import { API_BASE } from './api';
import { ContagemDeNaoLidas, Notificacao, PaginaDeNotificacoes } from './modelos';

/**
 * O sino (RF79, ADR-010): o contador de nao lidas e as acoes sobre as notificacoes.
 *
 * O contador fica num signal porque duas coisas o leem: o sino, que aparece no topo de
 * toda tela, e a pagina de notificacoes. Quem decide QUANDO atualizar e o Shell (ao
 * trocar de tela e a cada 60 segundos); este servico so sabe COMO.
 *
 * Marcar como lida diminui o contador na hora, sem esperar a proxima consulta: o numero
 * do sino nao pode ficar desatualizado logo depois do clique da propria pessoa.
 */
@Injectable({ providedIn: 'root' })
export class NotificacaoService {
  private readonly http = inject(HttpClient);

  private readonly naoLidasAtuais = signal(0);

  readonly naoLidas = this.naoLidasAtuais.asReadonly();

  /** Falha de rede aqui nao vira erro na tela: o sino so fica com o ultimo numero. */
  atualizarContador(): void {
    this.http.get<ContagemDeNaoLidas>(`${API_BASE}/notificacoes/nao-lidas`).subscribe({
      next: (contagem) => this.naoLidasAtuais.set(contagem.naoLidas),
      error: () => {
        // mantem o numero anterior; a proxima consulta tenta de novo
      },
    });
  }

  listar(pagina: number, tamanho: number): Observable<PaginaDeNotificacoes> {
    const parametros = new HttpParams().set('pagina', pagina).set('tamanho', tamanho);
    return this.http.get<PaginaDeNotificacoes>(`${API_BASE}/notificacoes`, { params: parametros });
  }

  /**
   * Os avisos de subida de nivel ainda nao lidos, entre os 10 mais recentes. O Shell
   * usa para decidir se abre o pop-up (JC0113). Dez basta: o Shell pergunta assim que o
   * contador do sino sobe, entao um aviso de nivel recem-criado esta no topo da lista.
   */
  buscarSubidasDeNivelNaoLidas(): Observable<Notificacao[]> {
    return this.listar(0, 10).pipe(
      map((pagina) => pagina.itens.filter((aviso) => aviso.tipo === 'NIVEL_ALCANCADO' && !aviso.lida)),
    );
  }

  marcarComoLida(notificacaoId: string): Observable<void> {
    return this.http
      .post<void>(`${API_BASE}/notificacoes/${notificacaoId}/lida`, null)
      .pipe(tap(() => this.naoLidasAtuais.set(Math.max(0, this.naoLidasAtuais() - 1))));
  }

  marcarTodasComoLidas(): Observable<void> {
    return this.http
      .post<void>(`${API_BASE}/notificacoes/lidas`, null)
      .pipe(tap(() => this.naoLidasAtuais.set(0)));
  }

  /** No logout: o proximo usuario nao pode ver o numero do anterior. */
  limpar(): void {
    this.naoLidasAtuais.set(0);
  }
}

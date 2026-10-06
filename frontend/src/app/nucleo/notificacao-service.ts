import { Injectable, inject, signal } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable, tap } from 'rxjs';

import { API_BASE } from './api';
import { ContagemDeNaoLidas, PaginaDeNotificacoes } from './modelos';

/** Quanto tempo o disco voador do sino anima depois que chega notificacao (JC0101). */
export const DURACAO_DA_CHEGADA_MS = 6000;

/**
 * O sino (RF79, ADR-010): o contador de nao lidas e as acoes sobre as notificacoes.
 *
 * O contador fica num signal porque duas coisas o leem: o sino, que aparece no topo de
 * toda tela, e a pagina de notificacoes. Quem decide QUANDO atualizar e o Shell (ao
 * trocar de tela e a cada 60 segundos); este servico so sabe COMO.
 *
 * Marcar como lida diminui o contador na hora, sem esperar a proxima consulta: o numero
 * do sino nao pode ficar desatualizado logo depois do clique da propria pessoa.
 *
 * "Chegou nova" (JC0101): quando uma consulta traz um numero MAIOR que o anterior, o
 * sino faz a animacao do disco voador por alguns segundos. A comparacao mora aqui, e
 * nao no componente, porque o jc-sino e recriado a cada troca de tela (ele vive no
 * cabecalho de cada pagina): um sino novo nao sabe o numero de antes, este servico sabe.
 */
@Injectable({ providedIn: 'root' })
export class NotificacaoService {
  private readonly http = inject(HttpClient);

  private readonly naoLidasAtuais = signal(0);
  private readonly chegouNovaAgora = signal(false);
  private temporizadorDaChegada: ReturnType<typeof setTimeout> | null = null;

  readonly naoLidas = this.naoLidasAtuais.asReadonly();
  readonly chegouNova = this.chegouNovaAgora.asReadonly();

  /** Falha de rede aqui nao vira erro na tela: o sino so fica com o ultimo numero. */
  atualizarContador(): void {
    this.http.get<ContagemDeNaoLidas>(`${API_BASE}/notificacoes/nao-lidas`).subscribe({
      next: (contagem) => this.receberContagem(contagem.naoLidas),
      error: () => {
        // mantem o numero anterior; a proxima consulta tenta de novo
      },
    });
  }

  listar(pagina: number, tamanho: number): Observable<PaginaDeNotificacoes> {
    const parametros = new HttpParams().set('pagina', pagina).set('tamanho', tamanho);
    return this.http.get<PaginaDeNotificacoes>(`${API_BASE}/notificacoes`, { params: parametros });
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

  /**
   * No logout: o proximo usuario nao pode ver o numero do anterior. Voltar a zero tambem
   * faz o proximo login com nao lidas tocar a animacao de chegada.
   */
  limpar(): void {
    this.naoLidasAtuais.set(0);
    this.pararChegada();
  }

  /** So a SUBIDA anima: diminuir (marcar como lida em outra aba) nao e novidade. */
  private receberContagem(quantidade: number): void {
    const anterior = this.naoLidasAtuais();
    this.naoLidasAtuais.set(quantidade);
    if (quantidade > anterior) {
      this.avisarChegada();
    }
  }

  /**
   * Liga a animacao e agenda o desligamento. Se chegar outra enquanto ela roda, o prazo
   * recomeca do zero. O setTimeout roda dentro da zona do Angular, e o sino le o signal,
   * entao a tela se atualiza sozinha quando ele desliga, mesmo com OnPush.
   */
  private avisarChegada(): void {
    this.pararChegada();
    this.chegouNovaAgora.set(true);
    this.temporizadorDaChegada = setTimeout(() => this.pararChegada(), DURACAO_DA_CHEGADA_MS);
  }

  private pararChegada(): void {
    if (this.temporizadorDaChegada !== null) {
      clearTimeout(this.temporizadorDaChegada);
      this.temporizadorDaChegada = null;
    }
    this.chegouNovaAgora.set(false);
  }
}

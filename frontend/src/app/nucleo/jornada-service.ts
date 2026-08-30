import { Injectable, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';

import { API_BASE } from './api';
import { DetalheFase, Trilha } from './modelos';

/**
 * Leitura da jornada do aluno: a trilha das 5 fases e o detalhe de uma fase.
 *
 * A trilha fica guardada num signal porque duas telas precisam dela ao mesmo
 * tempo: o dashboard (a trilha inteira) e o menu lateral (so o XP, em toda tela).
 * Sem esse cache, o menu lateral teria de refazer GET /api/jornada a cada
 * navegacao. Quem muda o estado no servidor chama recarregarTrilha() depois.
 */
@Injectable({ providedIn: 'root' })
export class JornadaService {
  private readonly trilhaAtual = signal<Trilha | null>(null);
  private readonly carregandoTrilha = signal(false);

  readonly trilha = this.trilhaAtual.asReadonly();
  readonly carregando = this.carregandoTrilha.asReadonly();

  constructor(private readonly http: HttpClient) {}

  /** Busca a trilha so se ainda nao houver nenhuma em memoria. */
  garantirTrilhaCarregada(): void {
    if (this.trilhaAtual() === null && !this.carregandoTrilha()) {
      this.recarregarTrilha();
    }
  }

  /** Forca uma nova busca. Chame depois de qualquer acao que mude o progresso. */
  recarregarTrilha(): void {
    this.carregandoTrilha.set(true);
    this.http.get<Trilha>(`${API_BASE}/jornada`).subscribe({
      next: (trilha) => {
        this.trilhaAtual.set(trilha);
        this.carregandoTrilha.set(false);
      },
      error: () => {
        this.carregandoTrilha.set(false);
      },
    });
  }

  limpar(): void {
    this.trilhaAtual.set(null);
  }

  obterDetalheDaFase(faseId: string): Observable<DetalheFase> {
    return this.http.get<DetalheFase>(`${API_BASE}/jornada/fases/${faseId}`);
  }

  /** Versao observavel da trilha, para a tela que precisa saber quando terminou. */
  buscarTrilha(): Observable<Trilha> {
    return this.http
      .get<Trilha>(`${API_BASE}/jornada`)
      .pipe(tap((trilha) => this.trilhaAtual.set(trilha)));
  }
}

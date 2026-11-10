import { Injectable, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';

import { API_BASE } from './api';
import {
  BeneficioDaFase,
  Conquistas,
  EmblemaDoCatalogo,
  PosicaoDaFrase,
  TrechoDaFrase,
} from './modelos';

/**
 * XP, nivel e emblemas do aluno. RF06, RF07, RF35, RF36.
 *
 * Espelha o JornadaService de proposito: guarda a resposta num signal porque duas
 * telas leem o mesmo dado ao mesmo tempo — o menu lateral (XP e nivel, em toda tela)
 * e a tela de conquistas. Sem esse cache o menu refaria a chamada a cada navegacao.
 *
 * Sao dois servicos, e nao um, porque sao dois modulos do backend: GET /api/jornada
 * devolve as fases e GET /api/gamificacao/conquistas devolve a gamificacao. Ate a
 * migration V13 o XP vinha junto da trilha; agora ele tem dono proprio, e a
 * composicao dos dois acontece aqui no navegador — que e o que permite ao backend
 * manter gamificacao sem nenhum modulo importando-o.
 */
@Injectable({ providedIn: 'root' })
export class GamificacaoService {
  private readonly http = inject(HttpClient);

  private readonly conquistasAtuais = signal<Conquistas | null>(null);
  private readonly carregandoConquistas = signal(false);

  readonly conquistas = this.conquistasAtuais.asReadonly();
  readonly carregando = this.carregandoConquistas.asReadonly();

  /** Busca so se ainda nao houver nada em memoria. */
  garantirConquistasCarregadas(): void {
    if (this.conquistasAtuais() === null && !this.carregandoConquistas()) {
      this.recarregar();
    }
  }

  /** Forca uma nova busca. Chame depois de qualquer acao que possa render XP. */
  recarregar(): void {
    this.carregandoConquistas.set(true);
    this.http.get<Conquistas>(`${API_BASE}/gamificacao/conquistas`).subscribe({
      next: (conquistas) => {
        this.conquistasAtuais.set(conquistas);
        this.carregandoConquistas.set(false);
      },
      error: () => {
        this.carregandoConquistas.set(false);
      },
    });
  }

  limpar(): void {
    this.conquistasAtuais.set(null);
  }

  /** Versao observavel, para a tela que precisa saber quando terminou. */
  buscarConquistas(): Observable<Conquistas> {
    return this.http
      .get<Conquistas>(`${API_BASE}/gamificacao/conquistas`)
      .pipe(tap((conquistas) => this.conquistasAtuais.set(conquistas)));
  }

  /**
   * O que o aluno ganha ao concluir a fase: os beneficios do professor dele, com os ja
   * conquistados marcados. RF13, RF77. Sem cache: so a introducao da fase usa.
   */
  listarBeneficiosDaFase(faseId: string): Observable<BeneficioDaFase[]> {
    return this.http.get<BeneficioDaFase[]>(`${API_BASE}/gamificacao/fases/${faseId}/beneficios`);
  }

  /**
   * A frase da jornada do aluno: uma posicao por fase, com o texto so nas conquistadas.
   * RF89. Sem cache: o dashboard e a conclusao da jornada buscam na hora.
   */
  buscarFrase(): Observable<PosicaoDaFrase[]> {
    return this.http.get<PosicaoDaFrase[]>(`${API_BASE}/gamificacao/frase`);
  }

  /** As fases com o trecho de cada uma, para a tela de Orientacoes do professor. RF89. */
  buscarFraseDoProfessor(): Observable<TrechoDaFrase[]> {
    return this.http.get<TrechoDaFrase[]>(`${API_BASE}/professor/frase`);
  }

  /** Cria ou troca o trecho da fase. RF89. */
  salvarTrecho(faseId: string, texto: string): Observable<TrechoDaFrase> {
    return this.http.put<TrechoDaFrase>(`${API_BASE}/professor/frase/fases/${faseId}`, { texto });
  }

  /** Deixa a fase sem trecho. RF89. */
  removerTrecho(faseId: string): Observable<void> {
    return this.http.delete<void>(`${API_BASE}/professor/frase/fases/${faseId}`);
  }

  /** As medalhas das fases com o nome atual, para o professor. RF90. */
  buscarEmblemasDoProfessor(): Observable<EmblemaDoCatalogo[]> {
    return this.http.get<EmblemaDoCatalogo[]>(`${API_BASE}/professor/emblemas`);
  }

  /** Troca o nome da medalha da fase de tal ordem. RF90. */
  renomearEmblema(faseOrdem: number, nome: string): Observable<EmblemaDoCatalogo> {
    return this.http.put<EmblemaDoCatalogo>(`${API_BASE}/professor/emblemas/fase/${faseOrdem}`, { nome });
  }
}

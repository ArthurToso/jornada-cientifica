import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { API_BASE } from './api';
import {
  AvaliacaoRealizada,
  Decisao,
  DetalheAvaliacao,
  Feedback,
  PendenteDeAvaliacao,
} from './modelos';

/** Fila de avaliacao do professor: o lado que fecha o fluxo da Fase 1. */
@Injectable({ providedIn: 'root' })
export class AvaliacaoService {
  constructor(private readonly http: HttpClient) {}

  listarPendentes(): Observable<PendenteDeAvaliacao[]> {
    return this.http.get<PendenteDeAvaliacao[]>(`${API_BASE}/avaliacao/pendentes`);
  }

  /** Pareceres que o professor logado ja deu. Quem e o professor sai do token. */
  listarAvaliadas(): Observable<AvaliacaoRealizada[]> {
    return this.http.get<AvaliacaoRealizada[]>(`${API_BASE}/avaliacao/avaliadas`);
  }

  obterDetalhe(submissaoId: string): Observable<DetalheAvaliacao> {
    return this.http.get<DetalheAvaliacao>(`${API_BASE}/avaliacao/submissoes/${submissaoId}`);
  }

  avaliar(submissaoId: string, decisao: Decisao, comentario: string): Observable<Feedback> {
    return this.http.post<Feedback>(`${API_BASE}/avaliacao/submissoes/${submissaoId}/feedback`, {
      decisao,
      comentario,
    });
  }
}

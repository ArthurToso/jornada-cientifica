import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { API_BASE } from './api';
import { Submissao, SubmissaoNoHistorico } from './modelos';

/**
 * Producao escrita do aluno numa etapa.
 *
 * Nao existe metodo de editar nem de apagar submissao, e isso e intencional:
 * submissao e imutavel (regra 1 do CLAUDE.md). Reenviar cria a versao seguinte.
 */
@Injectable({ providedIn: 'root' })
export class SubmissaoService {
  constructor(private readonly http: HttpClient) {}

  /** Historico da etapa, da versao mais recente para a mais antiga. */
  listarHistorico(etapaId: string): Observable<SubmissaoNoHistorico[]> {
    return this.http.get<SubmissaoNoHistorico[]>(
      `${API_BASE}/jornada/etapas/${etapaId}/submissoes`,
    );
  }

  /** Envia uma nova versao. Leva a etapa para EM_ANALISE, mesmo se ja aprovada. */
  submeter(etapaId: string, conteudo: string): Observable<Submissao> {
    return this.http.post<Submissao>(`${API_BASE}/jornada/etapas/${etapaId}/submissoes`, {
      conteudo,
    });
  }
}

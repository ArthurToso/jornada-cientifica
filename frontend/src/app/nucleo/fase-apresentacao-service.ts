import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { API_BASE } from './api';
import { FaseApresentada } from './modelos';

/**
 * As fases como a tela de cadastro as apresenta, antes de a pessoa ter conta.
 *
 * Separado do JornadaService de proposito: aquele e sempre a jornada de um aluno
 * logado (e guarda a trilha em cache para o menu); este e publico, nao tem token e
 * nao tem estado para guardar. A rota e liberada so para GET no SecurityConfig.
 */
@Injectable({ providedIn: 'root' })
export class FaseApresentacaoService {
  constructor(private readonly http: HttpClient) {}

  listarFases(): Observable<FaseApresentada[]> {
    return this.http.get<FaseApresentada[]>(`${API_BASE}/fases/apresentacao`);
  }
}

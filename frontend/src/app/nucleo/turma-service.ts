import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { API_BASE } from './api';
import { AlunoSemTurma, DetalheTurma, Matricula, Turma, TurmaDoAluno } from './modelos';

/**
 * Turmas e matriculas. RF87.
 *
 * Nenhum metodo manda o id de quem esta chamando: o professor e o aluno saem do
 * token, no servidor. E por construcao que um professor nao gerencia a turma de
 * outro nem um aluno pede a turma de outro — nao ha o que falsificar na requisicao.
 */
@Injectable({ providedIn: 'root' })
export class TurmaService {
  constructor(private readonly http: HttpClient) {}

  // --- professor ---------------------------------------------------------

  listarMinhasTurmas(): Observable<Turma[]> {
    return this.http.get<Turma[]>(`${API_BASE}/professor/turmas`);
  }

  obterDetalhe(turmaId: string): Observable<DetalheTurma> {
    return this.http.get<DetalheTurma>(`${API_BASE}/professor/turmas/${turmaId}`);
  }

  criar(nome: string, codigo: string, periodo: string): Observable<Turma> {
    return this.http.post<Turma>(`${API_BASE}/professor/turmas`, { nome, codigo, periodo });
  }

  /** Alunos cadastrados que nao estao em turma nenhuma, em ordem de nome. RF75 */
  listarAlunosSemTurma(): Observable<AlunoSemTurma[]> {
    return this.http.get<AlunoSemTurma[]>(`${API_BASE}/professor/turmas/alunos-sem-turma`);
  }

  /** Matricula pelo id, escolhido na lista de alunos sem turma. RF87, RF75 */
  matricular(turmaId: string, alunoId: string): Observable<Matricula> {
    return this.http.post<Matricula>(`${API_BASE}/professor/turmas/${turmaId}/matriculas`, {
      alunoId,
    });
  }

  /**
   * DELETE na rota, mas o servidor NAO apaga linha nenhuma: a matricula vira INATIVA
   * e fica no historico. Por isso a resposta e a matricula atualizada, e nao vazia.
   */
  desmatricular(turmaId: string, alunoId: string): Observable<Matricula> {
    return this.http.delete<Matricula>(
      `${API_BASE}/professor/turmas/${turmaId}/matriculas/${alunoId}`,
    );
  }

  // --- aluno -------------------------------------------------------------

  /**
   * As turmas em que o aluno esta hoje. Lista vazia quer dizer "sem turma" — e esse
   * aluno ainda nao tem jornada; os endpoints de /api/jornada respondem 409 com o
   * codigo ALUNO_SEM_TURMA ate um professor matricula-lo.
   */
  listarTurmasDoAluno(): Observable<TurmaDoAluno[]> {
    return this.http.get<TurmaDoAluno[]>(`${API_BASE}/aluno/turmas`);
  }
}

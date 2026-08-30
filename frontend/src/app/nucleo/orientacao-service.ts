import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { API_BASE } from './api';
import { FaseParaProfessor, Orientacao } from './modelos';

/** Publicacao da orientacao de uma fase pelo professor. RF10, RF13. */
@Injectable({ providedIn: 'root' })
export class OrientacaoService {
  constructor(private readonly http: HttpClient) {}

  listarFases(): Observable<FaseParaProfessor[]> {
    return this.http.get<FaseParaProfessor[]>(`${API_BASE}/professor/fases`);
  }

  /**
   * Publica (ou revisa) a orientacao, com anexo opcional.
   *
   * Vai como FormData e NAO como JSON porque o anexo viaja junto do texto na mesma
   * requisicao — e o formato multipart/form-data que o endpoint espera. Repare que
   * nao definimos o header Content-Type: o navegador precisa gera-lo sozinho, porque
   * ele inclui o "boundary" que separa as partes. Se fixassemos o header a mao, o
   * boundary sumiria e o servidor nao conseguiria separar o texto do arquivo.
   *
   * Reenviar sem arquivo mantem o anexo que ja estava publicado (regra do backend).
   */
  publicar(faseId: string, texto: string, anexo: File | null): Observable<Orientacao> {
    const formulario = new FormData();
    formulario.append('texto', texto);
    if (anexo !== null) {
      formulario.append('anexo', anexo, anexo.name);
    }
    return this.http.put<Orientacao>(
      `${API_BASE}/professor/fases/${faseId}/orientacao`,
      formulario,
    );
  }
}

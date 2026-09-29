import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { PerfilAcademico } from './modelos';

const ROTA = 'http://localhost:8080/api/usuarios/eu/perfil-academico';

@Injectable({ providedIn: 'root' })
export class PerfilAcademicoService {
  private readonly http = inject(HttpClient);

  obter(): Observable<PerfilAcademico> {
    return this.http.get<PerfilAcademico>(ROTA);
  }

  salvar(curso: string, universidade: string): Observable<PerfilAcademico> {
    return this.http.put<PerfilAcademico>(ROTA, { curso, universidade });
  }
}

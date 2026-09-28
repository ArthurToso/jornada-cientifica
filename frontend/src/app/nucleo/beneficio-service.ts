import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { API_BASE } from './api';
import { Beneficio, ConcessaoDoBeneficio } from './modelos';

/**
 * Cadastro dos beneficios do professor. RF76, ADR-009.
 *
 * Nenhum metodo manda o id do professor: ele sai do token, no servidor. O anexo tem
 * rotas proprias, como na orientacao, porque vai em multipart e o resto vai em JSON.
 */
@Injectable({ providedIn: 'root' })
export class BeneficioService {
  private readonly base = `${API_BASE}/professor/beneficios`;

  constructor(private readonly http: HttpClient) {}

  listar(): Observable<Beneficio[]> {
    return this.http.get<Beneficio[]>(this.base);
  }

  criar(faseId: string, titulo: string, descricao: string): Observable<Beneficio> {
    return this.http.post<Beneficio>(this.base, { faseId, titulo, descricao });
  }

  editar(id: string, faseId: string, titulo: string, descricao: string): Observable<Beneficio> {
    return this.http.put<Beneficio>(`${this.base}/${id}`, { faseId, titulo, descricao });
  }

  desativar(id: string): Observable<Beneficio> {
    return this.http.post<Beneficio>(`${this.base}/${id}/desativacao`, null);
  }

  reativar(id: string): Observable<Beneficio> {
    return this.http.post<Beneficio>(`${this.base}/${id}/reativacao`, null);
  }

  excluir(id: string): Observable<void> {
    return this.http.delete<void>(`${this.base}/${id}`);
  }

  /**
   * Poe ou troca o anexo. Sem Content-Type a mao: o navegador precisa gerar o
   * boundary do multipart (ver OrientacaoService.anexar).
   */
  anexar(id: string, arquivo: File): Observable<Beneficio> {
    const formulario = new FormData();
    formulario.append('anexo', arquivo, arquivo.name);
    return this.http.post<Beneficio>(`${this.base}/${id}/anexo`, formulario);
  }

  removerAnexo(id: string): Observable<Beneficio> {
    return this.http.delete<Beneficio>(`${this.base}/${id}/anexo`);
  }

  // --- uso do beneficio (RF78) ---

  listarConcessoes(id: string): Observable<ConcessaoDoBeneficio[]> {
    return this.http.get<ConcessaoDoBeneficio[]>(`${this.base}/${id}/concessoes`);
  }

  marcarUso(id: string, concessaoId: string): Observable<ConcessaoDoBeneficio> {
    return this.http.post<ConcessaoDoBeneficio>(`${this.base}/${id}/concessoes/${concessaoId}/uso`, null);
  }

  /** DELETE na rota, mas nada e apagado: o desfazer entra no historico do servidor. */
  desfazerUso(id: string, concessaoId: string): Observable<ConcessaoDoBeneficio> {
    return this.http.delete<ConcessaoDoBeneficio>(`${this.base}/${id}/concessoes/${concessaoId}/uso`);
  }

  // --- resgate pelo WhatsApp (RF84) ---

  ligarResgatePorWhatsapp(id: string): Observable<Beneficio> {
    return this.http.post<Beneficio>(`${this.base}/${id}/resgate-por-whatsapp`, null);
  }

  desligarResgatePorWhatsapp(id: string): Observable<Beneficio> {
    return this.http.delete<Beneficio>(`${this.base}/${id}/resgate-por-whatsapp`);
  }
}

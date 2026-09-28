import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { API_BASE } from './api';

/** identidade/api/TelefoneWhatsappDTO — so digitos (ex.: 5541999998888), ou nulo. */
export interface TelefoneWhatsapp {
  telefone: string | null;
}

/**
 * O telefone de WhatsApp do professor autenticado. RF83.
 *
 * Rotas proprias, fora do /usuarios/eu: o numero e dado pessoal e nao vem junto dos
 * dados da conta. So a tela de Configuracoes do professor o pede.
 */
@Injectable({ providedIn: 'root' })
export class WhatsappService {
  private readonly rota = `${API_BASE}/usuarios/eu/whatsapp`;

  constructor(private readonly http: HttpClient) {}

  obter(): Observable<TelefoneWhatsapp> {
    return this.http.get<TelefoneWhatsapp>(this.rota);
  }

  /** Vai como foi digitado, com mascara: quem normaliza e o servidor. */
  definir(telefone: string): Observable<TelefoneWhatsapp> {
    return this.http.put<TelefoneWhatsapp>(this.rota, { telefone });
  }

  remover(): Observable<void> {
    return this.http.delete<void>(this.rota);
  }
}

import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';

import { API_BASE } from '../api';
import { AuthService } from './auth-service';

/**
 * Anexa o JWT no header Authorization de toda chamada a nossa API.
 *
 * Interceptor funcional (o formato padrao desde o Angular 15): e uma funcao
 * registrada em provideHttpClient(withInterceptors([...])), nao uma classe.
 * `inject()` funciona aqui porque a funcao roda dentro do contexto de injecao
 * da requisicao.
 */
export const tokenInterceptor: HttpInterceptorFn = (requisicao, proximo) => {
  const auth = inject(AuthService);
  const token = auth.token();

  // Requisicao para fora da nossa API (ex.: fonte do Google) nunca leva o token.
  const ehChamadaDaNossaApi = requisicao.url.startsWith(API_BASE);
  if (token === null || !ehChamadaDaNossaApi) {
    return proximo(requisicao);
  }

  const requisicaoComToken = requisicao.clone({
    setHeaders: { Authorization: `Bearer ${token}` },
  });
  return proximo(requisicaoComToken);
};

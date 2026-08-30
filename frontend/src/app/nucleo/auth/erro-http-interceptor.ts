import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';

import { AuthService } from './auth-service';

/**
 * Trata 401 num lugar so: token ausente, invalido ou expirado derruba a sessao e
 * manda para o login. Sem isso, cada tela precisaria repetir essa checagem.
 *
 * O erro continua sendo propagado (throwError) para a tela poder desligar o
 * estado de carregamento. O 403 NAO passa por aqui: 403 e "esta autenticado mas
 * o papel nao permite", e ai a tela deve mostrar a mensagem, nao deslogar.
 */
export const erroHttpInterceptor: HttpInterceptorFn = (requisicao, proximo) => {
  const auth = inject(AuthService);
  const router = inject(Router);

  return proximo(requisicao).pipe(
    catchError((erro: unknown) => {
      const ehNaoAutorizado = erro instanceof HttpErrorResponse && erro.status === 401;
      const ehTentativaDeLogin = requisicao.url.endsWith('/auth/login');

      if (ehNaoAutorizado && !ehTentativaDeLogin) {
        auth.sair();
        router.navigate(['/login'], { queryParams: { expirou: true } });
      }
      return throwError(() => erro);
    }),
  );
};

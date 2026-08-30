import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';

import { Papel } from '../modelos';
import { AuthService } from './auth-service';

/**
 * Fabrica de guard por papel: `exigePapel('ALUNO')` protege /aluno/**,
 * `exigePapel('PROFESSOR')` protege /professor/**.
 *
 * Isto e conveniencia de navegacao, nao seguranca: qualquer um pode editar o
 * localStorage do proprio navegador. Quem de fato barra acesso e o @PreAuthorize
 * de cada endpoint do backend, que confere o papel dentro do JWT assinado.
 */
export function exigePapel(papelExigido: Papel): CanActivateFn {
  return () => {
    const auth = inject(AuthService);
    const router = inject(Router);

    if (!auth.autenticado()) {
      return router.createUrlTree(['/login']);
    }
    if (auth.papel() !== papelExigido) {
      // Logado com o papel errado: manda para a area a que ele tem direito,
      // em vez de devolver para o login e parecer que a sessao caiu.
      return router.createUrlTree([auth.rotaInicial()]);
    }
    return true;
  };
}

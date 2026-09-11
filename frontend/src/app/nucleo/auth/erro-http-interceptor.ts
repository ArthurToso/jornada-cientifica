import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';

import { AuthService } from './auth-service';

/** Codigo que o backend manda no ProblemDetail de quem ainda nao tem turma. */
const ALUNO_SEM_TURMA = 'ALUNO_SEM_TURMA';

/**
 * Trata 401 num lugar so: token ausente, invalido ou expirado derruba a sessao e
 * manda para o login. Sem isso, cada tela precisaria repetir essa checagem.
 *
 * O erro continua sendo propagado (throwError) para a tela poder desligar o
 * estado de carregamento. O 403 NAO passa por aqui: 403 e "esta autenticado mas
 * o papel nao permite", e ai a tela deve mostrar a mensagem, nao deslogar.
 *
 * O 409 de ALUNO_SEM_TURMA tambem mora aqui, pelo mesmo motivo do 401: ele pode vir
 * de QUALQUER rota do aluno — a trilha, o detalhe de fase, os tres envios de
 * submissao e as conquistas passam todos por obterOuIniciarJornada (ADR-006). Tratar
 * tela a tela seria repetir a mesma checagem em seis lugares e esquecer no setimo.
 *
 * A checagem e pelo CODIGO, e nao pelo texto da mensagem: mensagem e escrita para
 * humanos e pode ser reescrita sem aviso; codigo e contrato.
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
        return throwError(() => erro);
      }

      if (ehAlunoSemTurma(erro)) {
        router.navigate(['/sem-turma']);
      }
      return throwError(() => erro);
    }),
  );
};

function ehAlunoSemTurma(erro: unknown): boolean {
  if (!(erro instanceof HttpErrorResponse) || erro.status !== 409) {
    return false;
  }
  return erro.error?.codigo === ALUNO_SEM_TURMA;
}

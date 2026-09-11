import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { Router, provideRouter } from '@angular/router';

import { API_BASE } from '../api';
import { AuthService } from './auth-service';
import { erroHttpInterceptor } from './erro-http-interceptor';

/**
 * O interceptor e o unico lugar que traduz o 409 de "sem turma", entao e onde o
 * comportamento precisa estar preso. Testado com HttpTestingController, que devolve
 * a resposta que quisermos sem servidor nenhum.
 */
describe('erroHttpInterceptor', () => {
  let http: HttpClient;
  let servidor: HttpTestingController;
  let router: Router;
  let auth: AuthService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(withInterceptors([erroHttpInterceptor])),
        provideHttpClientTesting(),
        provideRouter([]),
      ],
    });

    http = TestBed.inject(HttpClient);
    servidor = TestBed.inject(HttpTestingController);
    router = TestBed.inject(Router);
    auth = TestBed.inject(AuthService);

    spyOn(router, 'navigate');
  });

  afterEach(() => {
    servidor.verify();
  });

  it('leva para /sem-turma quando o 409 traz o codigo ALUNO_SEM_TURMA', () => {
    http.get(`${API_BASE}/jornada`).subscribe({ error: () => undefined });

    servidor.expectOne(`${API_BASE}/jornada`).flush(
      { detail: 'Voce ainda nao esta matriculado em uma turma.', codigo: 'ALUNO_SEM_TURMA' },
      { status: 409, statusText: 'Conflict' },
    );

    expect(router.navigate).toHaveBeenCalledWith(['/sem-turma']);
  });

  /**
   * O sistema tem outros 409 (avaliar uma versao ja superada, matricular aluno que
   * ja esta em outra turma). Nenhum deles pode desviar a navegacao — por isso a
   * checagem e pelo codigo, e nao pelo status.
   */
  it('nao desvia em um 409 de outro motivo', () => {
    http.post(`${API_BASE}/professor/turmas`, {}).subscribe({ error: () => undefined });

    servidor.expectOne(`${API_BASE}/professor/turmas`).flush(
      { detail: 'Ja existe uma turma com o codigo TADS-MC-2026-1.' },
      { status: 409, statusText: 'Conflict' },
    );

    expect(router.navigate).not.toHaveBeenCalled();
  });

  it('nao derruba a sessao ao mandar para /sem-turma', () => {
    spyOn(auth, 'sair');

    http.get(`${API_BASE}/jornada`).subscribe({ error: () => undefined });

    servidor
      .expectOne(`${API_BASE}/jornada`)
      .flush({ codigo: 'ALUNO_SEM_TURMA' }, { status: 409, statusText: 'Conflict' });

    expect(auth.sair).not.toHaveBeenCalled();
  });

  it('continua derrubando a sessao no 401', () => {
    spyOn(auth, 'sair');

    http.get(`${API_BASE}/jornada`).subscribe({ error: () => undefined });

    servidor
      .expectOne(`${API_BASE}/jornada`)
      .flush({}, { status: 401, statusText: 'Unauthorized' });

    expect(auth.sair).toHaveBeenCalled();
    expect(router.navigate).toHaveBeenCalledWith(['/login'], { queryParams: { expirou: true } });
  });

  /** Um 401 no proprio login e credencial errada, e nao sessao expirada. */
  it('nao desloga quando o 401 vem da tentativa de login', () => {
    spyOn(auth, 'sair');

    http.post(`${API_BASE}/auth/login`, {}).subscribe({ error: () => undefined });

    servidor
      .expectOne(`${API_BASE}/auth/login`)
      .flush({}, { status: 401, statusText: 'Unauthorized' });

    expect(auth.sair).not.toHaveBeenCalled();
    expect(router.navigate).not.toHaveBeenCalled();
  });

  /** O erro tem de continuar chegando na tela, para ela desligar o "carregando". */
  it('propaga o erro mesmo depois de desviar', () => {
    const statusRecebidos: number[] = [];
    http.get(`${API_BASE}/jornada`).subscribe({
      error: (erro: { status: number }) => statusRecebidos.push(erro.status),
    });

    servidor
      .expectOne(`${API_BASE}/jornada`)
      .flush({ codigo: 'ALUNO_SEM_TURMA' }, { status: 409, statusText: 'Conflict' });

    expect(statusRecebidos).toEqual([409]);
  });
});

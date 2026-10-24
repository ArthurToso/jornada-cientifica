import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';

import { AuthService } from './auth-service';

describe('AuthService.alterarNome', () => {
  afterEach(() => {
    localStorage.removeItem('jc.usuario');
    localStorage.removeItem('jc.token');
  });

  // O menu le o nome deste signal: trocar o nome tem de aparecer sem novo login, e o
  // F5 nao pode trazer o nome antigo de volta do localStorage.
  it('atualiza o usuario da sessao e o localStorage, mantendo o token', () => {
    localStorage.setItem('jc.token', 'token-da-sessao');
    localStorage.setItem(
      'jc.usuario',
      JSON.stringify({ id: 'u1', nomeCompleto: 'Nome Antigo', emailInstitucional: 'a@ufpr.br', papel: 'ALUNO' }),
    );
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    const auth = TestBed.inject(AuthService);
    const http = TestBed.inject(HttpTestingController);

    auth.alterarNome('Nome Novo').subscribe();
    const pedido = http.expectOne('http://localhost:8080/api/usuarios/eu/nome');
    expect(pedido.request.method).toBe('PUT');
    expect(pedido.request.body).toEqual({ nomeCompleto: 'Nome Novo' });
    pedido.flush({ id: 'u1', nomeCompleto: 'Nome Novo', emailInstitucional: 'a@ufpr.br', papel: 'ALUNO' });

    expect(auth.usuario()?.nomeCompleto).toBe('Nome Novo');
    expect(JSON.parse(localStorage.getItem('jc.usuario') ?? '{}').nomeCompleto).toBe('Nome Novo');
    expect(auth.token()).toBe('token-da-sessao');
    http.verify();
  });
});

import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { BibliotecaService } from './biblioteca-service';

describe('BibliotecaService', () => {
  beforeEach(() => TestBed.configureTestingModule({
    providers: [provideHttpClient(), provideHttpClientTesting()],
  }));

  it('consulta somente o catálogo público com os filtros escolhidos pelo aluno', () => {
    const servico = TestBed.inject(BibliotecaService);
    const http = TestBed.inject(HttpTestingController);
    servico.buscar('métodos', 'fase-2', 'PDF').subscribe();

    const chamada = http.expectOne((req) => req.url.endsWith('/biblioteca/materiais'));
    expect(chamada.request.params.get('termo')).toBe('métodos');
    expect(chamada.request.params.get('faseId')).toBe('fase-2');
    expect(chamada.request.params.get('categoria')).toBe('PDF');
    chamada.flush([]);
  });

  it('pede os próprios materiais em rota separada para incluir os ocultos', () => {
    const servico = TestBed.inject(BibliotecaService);
    const http = TestBed.inject(HttpTestingController);
    servico.meusMateriais().subscribe();

    const chamada = http.expectOne('http://localhost:8080/api/biblioteca/meus-materiais');
    expect(chamada.request.method).toBe('GET');
    chamada.flush([]);
  });
});

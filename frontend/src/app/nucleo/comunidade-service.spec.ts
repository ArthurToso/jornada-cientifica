import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { ComunidadeService } from './comunidade-service';

describe('ComunidadeService', () => {
  beforeEach(() => TestBed.configureTestingModule({
    providers: [provideHttpClient(), provideHttpClientTesting()],
  }));

  it('publica a postagem com título, fase e o Delta do conteúdo', () => {
    const servico = TestBed.inject(ComunidadeService);
    const http = TestBed.inject(HttpTestingController);
    const conteudo = '{"ops":[{"insert":"Oi\\n"}]}';
    servico.publicar({ titulo: 'Dúvida', faseId: 'fase-1', conteudo }).subscribe();

    const chamada = http.expectOne('http://localhost:8080/api/comunidade/postagens');
    expect(chamada.request.method).toBe('POST');
    expect(chamada.request.body).toEqual({ titulo: 'Dúvida', faseId: 'fase-1', conteudo });
    chamada.flush({});
  });

  it('abre uma postagem pelo id', () => {
    const servico = TestBed.inject(ComunidadeService);
    const http = TestBed.inject(HttpTestingController);
    servico.obter('abc').subscribe();

    const chamada = http.expectOne('http://localhost:8080/api/comunidade/postagens/abc');
    expect(chamada.request.method).toBe('GET');
    chamada.flush({});
  });
});

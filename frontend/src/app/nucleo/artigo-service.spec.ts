import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';

import { ArtigoService } from './artigo-service';

describe('ArtigoService', () => {
  let service: ArtigoService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [ArtigoService, provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(ArtigoService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('carrega uma figura como blob para o interceptor anexar a autenticacao', () => {
    const blob = new Blob(['png'], { type: 'image/png' });
    service.figura('figura-1').subscribe((resultado) => expect(resultado).toBe(blob));

    const pedido = http.expectOne('http://localhost:8080/api/arquivos/figura-1');
    expect(pedido.request.method).toBe('GET');
    expect(pedido.request.responseType).toBe('blob');
    pedido.flush(blob);
  });
});

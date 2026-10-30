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

  describe('exportarParaOverleaf (JC0126)', () => {
    let clique: jasmine.Spy;

    // Sem estes espioes o teste baixaria um arquivo de verdade no Chrome do Karma.
    beforeEach(() => {
      spyOn(URL, 'createObjectURL').and.returnValue('blob:pacote');
      spyOn(URL, 'revokeObjectURL');
      clique = spyOn(HTMLAnchorElement.prototype, 'click');
    });

    it('pede o pacote como blob e baixa com o nome do Content-Disposition', () => {
      let terminou = false;
      service.exportarParaOverleaf().subscribe(() => (terminou = true));

      const pedido = http.expectOne('http://localhost:8080/api/artigo/exportacao');
      expect(pedido.request.method).toBe('GET');
      expect(pedido.request.responseType).toBe('blob');
      pedido.flush(new Blob(['zip']), {
        headers: { 'Content-Disposition': 'attachment; filename="meu-artigo.zip"' },
      });

      expect(terminou).toBeTrue();
      expect(clique).toHaveBeenCalledTimes(1);
      const link = clique.calls.mostRecent().object as HTMLAnchorElement;
      expect(link.download).toBe('meu-artigo.zip');
    });

    it('sem Content-Disposition usa o nome padrao do pacote', () => {
      service.exportarParaOverleaf().subscribe();

      http.expectOne('http://localhost:8080/api/artigo/exportacao').flush(new Blob(['zip']));

      const link = clique.calls.mostRecent().object as HTMLAnchorElement;
      expect(link.download).toBe('artigo-jornada.zip');
    });
  });

  it('carrega uma figura como blob para o interceptor anexar a autenticacao', () => {
    const blob = new Blob(['png'], { type: 'image/png' });
    service.figura('figura-1').subscribe((resultado) => expect(resultado).toBe(blob));

    const pedido = http.expectOne('http://localhost:8080/api/arquivos/figura-1');
    expect(pedido.request.method).toBe('GET');
    expect(pedido.request.responseType).toBe('blob');
    pedido.flush(blob);
  });
});

import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { FotoDePerfilService } from './foto-de-perfil-service';

const BASE = 'http://localhost:8080/api/arquivos/fotos-de-perfil';

describe('FotoDePerfilService', () => {
  let servico: FotoDePerfilService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    servico = TestBed.inject(FotoDePerfilService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('pede a foto de um usuário uma vez só, mesmo lida várias vezes', () => {
    const primeira = servico.foto('u1');
    servico.foto('u1');
    servico.foto('u1');

    const chamada = http.expectOne(BASE + '/u1');
    expect(chamada.request.responseType).toBe('blob');
    expect(primeira()).toBeUndefined();

    chamada.flush(new Blob([new Uint8Array([1])], { type: 'image/png' }));
    expect(typeof primeira()).toBe('string');
  });

  it('lembra quem não tem foto (404) e não pede de novo', () => {
    const foto = servico.foto('sem-foto');
    http.expectOne(BASE + '/sem-foto').flush(null, { status: 404, statusText: 'Not Found' });

    expect(foto()).toBeNull();
    servico.foto('sem-foto');
    http.expectNone(BASE + '/sem-foto');
  });

  it('trocar envia multipart e atualiza o avatar de quem está logado', () => {
    const foto = servico.foto('eu');
    http.expectOne(BASE + '/eu').flush(null, { status: 404, statusText: 'Not Found' });

    const arquivo = new File([new Uint8Array([1])], 'eu.png', { type: 'image/png' });
    servico.trocar('eu', arquivo).subscribe();
    const chamada = http.expectOne((r) => r.method === 'PUT' && r.url === BASE + '/eu');
    expect(chamada.request.body instanceof FormData).toBeTrue();
    chamada.flush(null, { status: 204, statusText: 'No Content' });

    expect(typeof foto()).toBe('string');
  });

  it('remover volta o avatar para as iniciais', () => {
    const foto = servico.foto('eu');
    http.expectOne(BASE + '/eu').flush(new Blob([new Uint8Array([1])], { type: 'image/png' }));

    servico.remover('eu').subscribe();
    http.expectOne((r) => r.method === 'DELETE' && r.url === BASE + '/eu').flush(null, { status: 204, statusText: 'No Content' });

    expect(foto()).toBeNull();
  });
});

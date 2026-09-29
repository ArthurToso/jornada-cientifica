import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting, HttpTestingController } from '@angular/common/http/testing';

import { PerfilAcademicoService } from './perfil-academico-service';

describe('PerfilAcademicoService', () => {
  let service: PerfilAcademicoService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [PerfilAcademicoService, provideHttpClient(), provideHttpClientTesting()] });
    service = TestBed.inject(PerfilAcademicoService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('carrega o perfil do aluno', () => {
    service.obter().subscribe((perfil) => expect(perfil.curso).toBe('TADS'));
    http.expectOne('http://localhost:8080/api/usuarios/eu/perfil-academico').flush({ curso: 'TADS', universidade: 'UFPR' });
  });

  it('salva curso e universidade', () => {
    service.salvar('TADS', 'UFPR').subscribe();
    const pedido = http.expectOne('http://localhost:8080/api/usuarios/eu/perfil-academico');
    expect(pedido.request.method).toBe('PUT');
    expect(pedido.request.body).toEqual({ curso: 'TADS', universidade: 'UFPR' });
  });
});

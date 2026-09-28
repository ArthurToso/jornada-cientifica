import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';

import { WhatsappDoProfessor } from './whatsapp-do-professor';

const ROTA = 'http://localhost:8080/api/usuarios/eu/whatsapp';

describe('WhatsappDoProfessor', () => {
  let http: HttpTestingController;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [WhatsappDoProfessor],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();
    http = TestBed.inject(HttpTestingController);
  });

  function abrir(gravado: string | null) {
    const fixture = TestBed.createComponent(WhatsappDoProfessor);
    fixture.detectChanges();
    http.expectOne(ROTA).flush({ telefone: gravado });
    fixture.detectChanges();
    return fixture.componentInstance;
  }

  it('mostra o numero gravado ja com a mascara', () => {
    const tela = abrir('5541999998888');

    expect(tela.telefone()).toBe('+55 (41) 99999-8888');
    expect(tela.podeSalvar()).toBeFalse();
  });

  it('so libera salvar com numero valido e diferente do gravado', () => {
    const tela = abrir(null);

    tela.aoDigitar('4199999');
    expect(tela.podeSalvar()).toBeFalse();

    tela.aoDigitar('41999998888');
    expect(tela.telefone()).toBe('+55 (41) 99999-8888');
    expect(tela.podeSalvar()).toBeTrue();
  });

  it('salva mandando o que foi digitado e guarda o que o servidor devolveu', () => {
    const tela = abrir(null);
    tela.aoDigitar('41999998888');

    tela.salvar();
    const pedido = http.expectOne(ROTA);
    expect(pedido.request.method).toBe('PUT');
    expect(pedido.request.body).toEqual({ telefone: '+55 (41) 99999-8888' });
    pedido.flush({ telefone: '5541999998888' });

    expect(tela.gravado()).toBe('+55 (41) 99999-8888');
    expect(tela.sucesso()).toBe('Telefone salvo.');
  });

  it('remover limpa o campo', () => {
    const tela = abrir('5541999998888');

    tela.remover();
    http.expectOne((pedido) => pedido.method === 'DELETE' && pedido.url === ROTA).flush(null);

    expect(tela.telefone()).toBe('');
    expect(tela.gravado()).toBe('');
  });
});

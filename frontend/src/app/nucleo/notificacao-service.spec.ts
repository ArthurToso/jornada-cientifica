import { TestBed, fakeAsync, tick } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';

import { DURACAO_DA_CHEGADA_MS, NotificacaoService } from './notificacao-service';

describe('NotificacaoService', () => {
  let service: NotificacaoService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    service = TestBed.inject(NotificacaoService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  function contadorEm(naoLidas: number): void {
    service.atualizarContador();
    http.expectOne('http://localhost:8080/api/notificacoes/nao-lidas').flush({ naoLidas });
  }

  it('o contador vem da API', () => {
    contadorEm(3);

    expect(service.naoLidas()).toBe(3);
  });

  it('falha na consulta mantem o ultimo numero', () => {
    contadorEm(2);
    service.atualizarContador();
    http.expectOne('http://localhost:8080/api/notificacoes/nao-lidas')
      .flush(null, { status: 500, statusText: 'Server Error' });

    expect(service.naoLidas()).toBe(2);
  });

  it('marcar uma como lida diminui o contador na hora', () => {
    contadorEm(3);

    service.marcarComoLida('n1').subscribe();
    const requisicao = http.expectOne('http://localhost:8080/api/notificacoes/n1/lida');
    expect(requisicao.request.method).toBe('POST');
    requisicao.flush(null);

    expect(service.naoLidas()).toBe(2);
  });

  it('marcar todas zera o contador', () => {
    contadorEm(5);

    service.marcarTodasComoLidas().subscribe();
    http.expectOne('http://localhost:8080/api/notificacoes/lidas').flush(null);

    expect(service.naoLidas()).toBe(0);
  });

  it('numero que sobe liga a chegada, e ela desliga sozinha depois do prazo', fakeAsync(() => {
    contadorEm(2);
    expect(service.chegouNova()).toBeTrue();

    tick(DURACAO_DA_CHEGADA_MS);

    expect(service.chegouNova()).toBeFalse();
  }));

  it('numero igual ou menor nao liga a chegada', fakeAsync(() => {
    contadorEm(3);
    tick(DURACAO_DA_CHEGADA_MS);

    contadorEm(3);
    expect(service.chegouNova()).toBeFalse();
    contadorEm(1);
    expect(service.chegouNova()).toBeFalse();
  }));

  it('outra chegada no meio recomeca o prazo', fakeAsync(() => {
    contadorEm(1);
    tick(4000);
    contadorEm(2);

    tick(4000);
    expect(service.chegouNova()).toBeTrue();

    tick(DURACAO_DA_CHEGADA_MS - 4000);
    expect(service.chegouNova()).toBeFalse();
  }));

  it('limpar desliga a chegada e faz o proximo login animar de novo', fakeAsync(() => {
    contadorEm(4);
    service.limpar();
    expect(service.chegouNova()).toBeFalse();

    contadorEm(4);
    expect(service.chegouNova()).toBeTrue();
    tick(DURACAO_DA_CHEGADA_MS);
  }));

  it('lista pede a pagina e o tamanho', () => {
    service.listar(1, 20).subscribe();

    const requisicao = http.expectOne((r) => r.url === 'http://localhost:8080/api/notificacoes');
    expect(requisicao.request.params.get('pagina')).toBe('1');
    expect(requisicao.request.params.get('tamanho')).toBe('20');
    requisicao.flush({ itens: [], pagina: 1, tamanho: 20, total: 0 });
  });
});

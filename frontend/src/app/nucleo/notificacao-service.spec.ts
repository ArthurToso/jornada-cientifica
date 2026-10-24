import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';

import { NotificacaoService } from './notificacao-service';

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

  it('limpar zera o contador para o proximo usuario', () => {
    contadorEm(4);

    service.limpar();

    expect(service.naoLidas()).toBe(0);
  });

  it('subidas de nivel nao lidas: so NIVEL_ALCANCADO e so as nao lidas', () => {
    let recebidas: string[] = [];
    service.buscarSubidasDeNivelNaoLidas().subscribe((avisos) => {
      recebidas = avisos.map((aviso) => aviso.id);
    });

    const requisicao = http.expectOne((r) => r.url === 'http://localhost:8080/api/notificacoes');
    expect(requisicao.request.params.get('pagina')).toBe('0');
    expect(requisicao.request.params.get('tamanho')).toBe('10');
    requisicao.flush({
      itens: [
        { id: 'n1', tipo: 'NIVEL_ALCANCADO', titulo: 'Novo nível: Aprendiz', texto: '', link: '', lida: false, criadaEm: '' },
        { id: 'n2', tipo: 'AVALIACAO_APROVADA', titulo: '', texto: '', link: '', lida: false, criadaEm: '' },
        { id: 'n3', tipo: 'NIVEL_ALCANCADO', titulo: 'Novo nível: Iniciante', texto: '', link: '', lida: true, criadaEm: '' },
      ],
      pagina: 0,
      tamanho: 10,
      total: 3,
    });

    expect(recebidas).toEqual(['n1']);
  });

  it('lista pede a pagina e o tamanho', () => {
    service.listar(1, 20).subscribe();

    const requisicao = http.expectOne((r) => r.url === 'http://localhost:8080/api/notificacoes');
    expect(requisicao.request.params.get('pagina')).toBe('1');
    expect(requisicao.request.params.get('tamanho')).toBe('20');
    requisicao.flush({ itens: [], pagina: 1, tamanho: 20, total: 0 });
  });
});

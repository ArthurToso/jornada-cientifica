import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { Router, provideRouter } from '@angular/router';

import { Notificacao } from '../../nucleo/modelos';
import { Notificacoes } from './notificacoes';

const URL_LISTA = 'http://localhost:8080/api/notificacoes';

function aviso(id: string, lida: boolean): Notificacao {
  return {
    id,
    tipo: 'AVALIACAO_APROVADA',
    titulo: `Entrega aprovada: etapa ${id}`,
    texto: 'O professor aprovou sua entrega. Veja o parecer.',
    link: `/aluno/fases/f1/etapas/${id}/resultado`,
    lida,
    criadaEm: new Date().toISOString(),
  };
}

describe('Notificacoes', () => {
  let fixture: ComponentFixture<Notificacoes>;
  let http: HttpTestingController;
  let router: Router;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    });
    http = TestBed.inject(HttpTestingController);
    router = TestBed.inject(Router);
    spyOn(router, 'navigateByUrl').and.resolveTo(true);
    fixture = TestBed.createComponent(Notificacoes);
    fixture.detectChanges();
  });

  afterEach(() => http.verify());

  function tela(): HTMLElement {
    return fixture.nativeElement as HTMLElement;
  }

  function responderPagina(pagina: number, itens: Notificacao[], total: number): void {
    const requisicao = http.expectOne(
      (r) => r.url === URL_LISTA && r.params.get('pagina') === String(pagina),
    );
    expect(requisicao.request.params.get('tamanho')).toBe('20');
    requisicao.flush({ itens, pagina, tamanho: 20, total });
    fixture.detectChanges();
  }

  function botaoCarregarMais(): HTMLElement | null {
    return tela().querySelector('.jc-notificacoes__mais jc-botao button');
  }

  it('carrega a primeira pagina ao abrir', () => {
    responderPagina(0, [aviso('e1', false), aviso('e2', true)], 2);

    expect(tela().querySelectorAll('.jc-notificacoes__item').length).toBe(2);
    expect(tela().querySelectorAll('.jc-notificacoes__item--nao-lida').length).toBe(1);
    expect(botaoCarregarMais()).toBeNull();
  });

  it('carregar mais acrescenta a pagina seguinte e some quando acaba', () => {
    const primeira: Notificacao[] = [];
    for (let i = 0; i < 20; i++) {
      primeira.push(aviso(`a${i}`, true));
    }
    responderPagina(0, primeira, 21);
    expect(botaoCarregarMais()).not.toBeNull();

    (botaoCarregarMais() as HTMLButtonElement).click();
    responderPagina(1, [aviso('b0', true)], 21);

    expect(tela().querySelectorAll('.jc-notificacoes__item').length).toBe(21);
    expect(botaoCarregarMais()).toBeNull();
  });

  it('clicar num aviso nao lido marca e navega para o link', () => {
    responderPagina(0, [aviso('e1', false)], 1);

    (tela().querySelector('.jc-notificacoes__item') as HTMLButtonElement).click();
    http.expectOne(`${URL_LISTA}/e1/lida`).flush(null);

    expect(router.navigateByUrl).toHaveBeenCalledWith('/aluno/fases/f1/etapas/e1/resultado');
  });

  it('marcar todas tira o destaque de todos os itens', () => {
    responderPagina(0, [aviso('e1', false), aviso('e2', false)], 2);

    fixture.componentInstance.marcarTodas();
    http.expectOne(`${URL_LISTA}/lidas`).flush(null);
    fixture.detectChanges();

    expect(tela().querySelector('.jc-notificacoes__item--nao-lida')).toBeNull();
  });

  it('lista vazia mostra o estado vazio', () => {
    responderPagina(0, [], 0);

    expect(tela().textContent).toContain('Nenhuma notificação por enquanto.');
  });

  it('erro na API mostra o aviso de erro', () => {
    http.expectOne((r) => r.url === URL_LISTA).flush(null, { status: 500, statusText: 'Server Error' });
    fixture.detectChanges();

    expect(tela().textContent).toContain('Não foi possível carregar as notificações');
  });
});

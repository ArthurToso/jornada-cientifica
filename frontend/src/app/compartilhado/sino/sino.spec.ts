import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { Router, provideRouter } from '@angular/router';

import { Notificacao } from '../../nucleo/modelos';
import { NotificacaoService } from '../../nucleo/notificacao-service';
import { Sino } from './sino';

const URL_LISTA = 'http://localhost:8080/api/notificacoes';

function aviso(id: string, lida: boolean): Notificacao {
  return {
    id,
    tipo: 'AVALIACAO_REVISAO',
    titulo: 'Revisão pedida: Introdução',
    texto: 'O professor pediu ajustes. Leia o parecer e envie uma nova versão.',
    link: `/aluno/fases/f2/etapas/${id}/resultado`,
    lida,
    criadaEm: new Date().toISOString(),
  };
}

describe('Sino', () => {
  let fixture: ComponentFixture<Sino>;
  let http: HttpTestingController;
  let router: Router;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    });
    http = TestBed.inject(HttpTestingController);
    router = TestBed.inject(Router);
    spyOn(router, 'navigateByUrl').and.resolveTo(true);
    fixture = TestBed.createComponent(Sino);
    fixture.detectChanges();
  });

  afterEach(() => http.verify());

  function tela(): HTMLElement {
    return fixture.nativeElement as HTMLElement;
  }

  function comNaoLidas(quantidade: number): void {
    const service = TestBed.inject(NotificacaoService);
    service.atualizarContador();
    http.expectOne(`${URL_LISTA}/nao-lidas`).flush({ naoLidas: quantidade });
    fixture.detectChanges();
  }

  function abrirCom(itens: Notificacao[]): void {
    (tela().querySelector('.jc-sino__botao') as HTMLButtonElement).click();
    http.expectOne((r) => r.url === URL_LISTA).flush({ itens, pagina: 0, tamanho: 10, total: itens.length });
    fixture.detectChanges();
  }

  it('esconde a pastilha sem nao lidas e diz isso no aria-label', () => {
    comNaoLidas(0);

    expect(tela().querySelector('.jc-sino__pastilha')).toBeNull();
    expect(tela().querySelector('.jc-sino__botao')?.getAttribute('aria-label')).toBe('Notificações, nenhuma não lida');
  });

  it('mostra 9+ acima de nove, com o numero exato no aria-label', () => {
    comNaoLidas(12);

    expect(tela().querySelector('.jc-sino__pastilha')?.textContent?.trim()).toBe('9+');
    expect(tela().querySelector('.jc-sino__botao')?.getAttribute('aria-label')).toBe('Notificações, 12 não lidas');
  });

  it('abrir busca as 10 mais recentes e nao marca nada', () => {
    abrirCom([aviso('e1', false), aviso('e2', true)]);

    expect(tela().querySelectorAll('.jc-sino__item').length).toBe(2);
    expect(tela().querySelectorAll('.jc-sino__item--nao-lida').length).toBe(1);
    expect(tela().querySelector('.jc-sino__botao')?.getAttribute('aria-expanded')).toBe('true');
    http.expectNone((r) => r.method === 'POST');
  });

  it('clicar num aviso nao lido marca aquele id e navega para o link', () => {
    abrirCom([aviso('e1', false)]);

    (tela().querySelector('.jc-sino__item') as HTMLButtonElement).click();
    http.expectOne(`${URL_LISTA}/e1/lida`).flush(null);

    expect(router.navigateByUrl).toHaveBeenCalledWith('/aluno/fases/f2/etapas/e1/resultado');
  });

  it('clicar num aviso ja lido so navega', () => {
    abrirCom([aviso('e2', true)]);

    (tela().querySelector('.jc-sino__item') as HTMLButtonElement).click();

    expect(router.navigateByUrl).toHaveBeenCalledWith('/aluno/fases/f2/etapas/e2/resultado');
  });

  it('marcar todas chama o endpoint e tira o destaque dos itens', () => {
    comNaoLidas(1);
    abrirCom([aviso('e1', false)]);

    (tela().querySelector('.jc-sino__marcar-todas') as HTMLButtonElement).click();
    http.expectOne(`${URL_LISTA}/lidas`).flush(null);
    fixture.detectChanges();

    expect(tela().querySelector('.jc-sino__item--nao-lida')).toBeNull();
  });

  it('Esc fecha o painel e devolve o foco ao sino', () => {
    abrirCom([]);

    document.dispatchEvent(new KeyboardEvent('keydown', { key: 'Escape' }));
    fixture.detectChanges();

    expect(tela().querySelector('.jc-sino__painel')).toBeNull();
    expect(document.activeElement).toBe(tela().querySelector('.jc-sino__botao'));
  });

  it('ver todas leva a pagina completa do papel de quem esta logado', () => {
    abrirCom([]);

    const link = tela().querySelector('.jc-sino__ver-todas') as HTMLAnchorElement;
    expect(link.getAttribute('href')).toBe('/aluno/notificacoes');
  });

  it('sem nao lidas o sino fica parado, sem aneis de radar', () => {
    comNaoLidas(0);

    expect(tela().querySelector('.jc-sino__desenho')).not.toBeNull();
    expect(tela().querySelector('.jc-sino__radar')).toBeNull();
    expect(tela().querySelector('.jc-sino__botao--tocando')).toBeNull();
  });

  it('com nao lidas o sino toca, e continua tocando enquanto houver alguma', () => {
    comNaoLidas(2);

    expect(tela().querySelectorAll('.jc-sino__anel').length).toBe(2);
    expect(tela().querySelector('.jc-sino__botao--tocando')).not.toBeNull();

    // A proxima consulta traz o mesmo numero: nada mudou, o sino segue tocando.
    comNaoLidas(2);

    expect(tela().querySelector('.jc-sino__botao--tocando')).not.toBeNull();
    expect(tela().querySelector('.jc-sino__pastilha')?.textContent?.trim()).toBe('2');
  });

  it('ler tudo volta o sino para o estado sem novidade', () => {
    comNaoLidas(1);
    abrirCom([aviso('e1', false)]);

    (tela().querySelector('.jc-sino__marcar-todas') as HTMLButtonElement).click();
    http.expectOne(`${URL_LISTA}/lidas`).flush(null);
    fixture.detectChanges();

    expect(tela().querySelector('.jc-sino__botao--tocando')).toBeNull();
    expect(tela().querySelector('.jc-sino__radar')).toBeNull();
  });

  it('lista vazia mostra o estado vazio', () => {
    abrirCom([]);

    expect(tela().textContent).toContain('Nenhuma notificação por enquanto.');
  });
});

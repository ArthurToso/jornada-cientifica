import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter } from '@angular/router';

import { PostagemResumo } from '../../nucleo/modelos';
import { Comunidade } from './comunidade';

const URL_LISTA = 'http://localhost:8080/api/comunidade/postagens';

function postagem(id: string, titulo: string): PostagemResumo {
  return {
    id,
    titulo,
    faseId: 'fase-1',
    ordemFase: 1,
    nomeFase: 'Aprendiz de Título',
    autorId: 'autor-1',
    nomeAutor: 'Ana Souza',
    publicadaEm: new Date().toISOString(),
    fixada: false,
  };
}

describe('Comunidade', () => {
  let fixture: ComponentFixture<Comunidade>;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    });
    http = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(Comunidade);
    fixture.detectChanges();
  });

  afterEach(() => http.verify());

  function tela(): HTMLElement {
    return fixture.nativeElement as HTMLElement;
  }

  it('mostra as postagens na ordem que o servidor mandou, com fase e autor', () => {
    http.expectOne(URL_LISTA).flush([postagem('p2', 'Mais recente'), postagem('p1', 'Mais antiga')]);
    fixture.detectChanges();

    const titulos = Array.from(tela().querySelectorAll('.comunidade__titulo')).map((t) => t.textContent?.trim());
    expect(titulos).toEqual(['Mais recente', 'Mais antiga']);
    expect(tela().querySelector('.comunidade__fase')?.textContent).toContain('Fase 1 · Aprendiz de Título');
    expect(tela().querySelector('.comunidade__meta')?.textContent).toContain('Ana Souza');
  });

  it('cada postagem leva para a leitura dela', () => {
    http.expectOne(URL_LISTA).flush([postagem('p1', 'Dúvida')]);
    fixture.detectChanges();

    const link = tela().querySelector('a.comunidade__item') as HTMLAnchorElement;
    expect(link.getAttribute('href')).toBe('/aluno/comunidade/p1');
  });

  it('marca a postagem fixada com selo e destaque', () => {
    const fixada = postagem('p1', 'Aviso da professora');
    fixada.fixada = true;
    http.expectOne(URL_LISTA).flush([fixada, postagem('p2', 'Dúvida')]);
    fixture.detectChanges();

    const itens = tela().querySelectorAll('a.comunidade__item');
    expect(itens[0].classList).toContain('comunidade__item--fixada');
    expect(itens[0].querySelector('.comunidade__selo')?.textContent).toContain('Fixada');
    expect(itens[1].querySelector('.comunidade__selo')).toBeNull();
  });

  it('sem postagens, convida a começar a conversa', () => {
    http.expectOne(URL_LISTA).flush([]);
    fixture.detectChanges();

    expect(tela().querySelector('jc-vazio')?.textContent).toContain('Nenhuma postagem ainda');
  });
});

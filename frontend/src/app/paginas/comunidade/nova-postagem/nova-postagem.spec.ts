import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { Router, provideRouter } from '@angular/router';

import { NovaPostagem } from './nova-postagem';

const URL_FASES = 'http://localhost:8080/api/comunidade/fases';
const URL_POSTAGENS = 'http://localhost:8080/api/comunidade/postagens';
const DELTA = '{"ops":[{"insert":"Alguém já fez a Fase 2?\\n"}]}';

describe('NovaPostagem', () => {
  let fixture: ComponentFixture<NovaPostagem>;
  let componente: NovaPostagem;
  let http: HttpTestingController;
  let router: Router;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    });
    http = TestBed.inject(HttpTestingController);
    router = TestBed.inject(Router);
    spyOn(router, 'navigate').and.resolveTo(true);
    fixture = TestBed.createComponent(NovaPostagem);
    componente = fixture.componentInstance;
    fixture.detectChanges();
    http.expectOne(URL_FASES).flush([
      { id: 'fase-1', ordem: 1, nome: 'Aprendiz de Título' },
      { id: 'fase-2', ordem: 2, nome: 'Especialista em Introdução' },
    ]);
    fixture.detectChanges();
  });

  afterEach(() => http.verify());

  /** O Quill nao roda de verdade no teste; preenche o que ele emitiria. */
  function preencherTudo(): void {
    componente.titulo.set('Dúvida sobre a introdução');
    componente.faseId.set('fase-2');
    componente.conteudo.set(DELTA);
    componente.palavras.set(5);
  }

  it('lista as fases no seletor', () => {
    const opcoes = (fixture.nativeElement as HTMLElement).querySelectorAll('#postagem-fase option');
    expect(opcoes.length).toBe(3);
    expect(opcoes[2].textContent).toContain('Fase 2 · Especialista em Introdução');
  });

  it('só deixa publicar com título, fase e texto', () => {
    expect(componente.podePublicar()).toBeFalse();

    preencherTudo();
    expect(componente.podePublicar()).toBeTrue();

    // Editor vazio: o Delta existe, mas nao ha texto.
    componente.palavras.set(0);
    expect(componente.podePublicar()).toBeFalse();

    // RF63: 5.000 palavras cabem, 5.001 nao.
    componente.palavras.set(5000);
    expect(componente.podePublicar()).toBeTrue();
    componente.palavras.set(5001);
    expect(componente.podePublicar()).toBeFalse();
  });

  it('publica e abre a postagem criada', () => {
    preencherTudo();
    componente.publicar();

    const chamada = http.expectOne(URL_POSTAGENS);
    expect(chamada.request.method).toBe('POST');
    expect(chamada.request.body).toEqual({ titulo: 'Dúvida sobre a introdução', faseId: 'fase-2', conteudo: DELTA });
    chamada.flush({ id: 'nova' });

    expect(router.navigate).toHaveBeenCalledWith(['/aluno/comunidade', 'nova']);
  });

  it('mostra a recusa do servidor e libera o botão de novo', () => {
    preencherTudo();
    componente.publicar();

    http.expectOne(URL_POSTAGENS).flush(
      { detail: 'A fase informada nao existe.' },
      { status: 400, statusText: 'Bad Request' },
    );
    fixture.detectChanges();

    expect(componente.erro()).toBe('A fase informada nao existe.');
    expect(componente.podePublicar()).toBeTrue();
  });
});

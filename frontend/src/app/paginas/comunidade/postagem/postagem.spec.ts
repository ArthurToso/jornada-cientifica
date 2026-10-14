import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ActivatedRoute, Router, convertToParamMap, provideRouter } from '@angular/router';

import { Postagem as PostagemDaComunidade } from '../../../nucleo/modelos';
import { Postagem } from './postagem';

const URL_POSTAGEM = 'http://localhost:8080/api/comunidade/postagens/p1';

function postagem(podeExcluir: boolean, podeFixar = false, fixada = false): PostagemDaComunidade {
  return {
    id: 'p1',
    titulo: 'Dúvida',
    faseId: 'fase-1',
    ordemFase: 1,
    nomeFase: 'Aprendiz de Título',
    autorId: 'autor-1',
    nomeAutor: 'Ana Souza',
    publicadaEm: new Date().toISOString(),
    conteudo: '{"ops":[{"insert":"Oi\\n"}]}',
    podeExcluir,
    podeFixar,
    fixada,
  };
}

describe('Postagem', () => {
  let fixture: ComponentFixture<Postagem>;
  let http: HttpTestingController;
  let router: Router;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        provideRouter([]),
        { provide: ActivatedRoute, useValue: { snapshot: { paramMap: convertToParamMap({ postagemId: 'p1' }) } } },
      ],
    });
    http = TestBed.inject(HttpTestingController);
    router = TestBed.inject(Router);
    spyOn(router, 'navigate').and.resolveTo(true);
    fixture = TestBed.createComponent(Postagem);
    fixture.detectChanges();
  });

  /** Os comentarios sao buscados pelo componente filho; aqui so interessa a postagem. */
  function responderComentarios(): void {
    http.expectOne(URL_POSTAGEM + '/comentarios').flush([]);
  }

  function botaoExcluir(): HTMLElement | null {
    return (fixture.nativeElement as HTMLElement).querySelector('jc-botao[variante="destrutivo-texto"]');
  }

  it('mostra Excluir postagem quando o servidor libera', () => {
    http.expectOne(URL_POSTAGEM).flush(postagem(true));
    fixture.detectChanges();
    responderComentarios();

    expect(botaoExcluir()?.textContent).toContain('Excluir postagem');
  });

  it('esconde Excluir postagem de quem não pode', () => {
    http.expectOne(URL_POSTAGEM).flush(postagem(false));
    fixture.detectChanges();
    responderComentarios();

    expect(botaoExcluir()).toBeNull();
  });

  it('só o professor vê o botão de fixar', () => {
    http.expectOne(URL_POSTAGEM).flush(postagem(false, false));
    fixture.detectChanges();
    responderComentarios();

    expect((fixture.nativeElement as HTMLElement).querySelector('jc-botao[variante="secundario"]')).toBeNull();
  });

  it('professor fixa e a tela passa a mostrar Desafixar', () => {
    http.expectOne(URL_POSTAGEM).flush(postagem(true, true, false));
    fixture.detectChanges();
    responderComentarios();

    fixture.componentInstance.alternarFixacao();
    const chamada = http.expectOne(URL_POSTAGEM + '/fixacao');
    expect(chamada.request.method).toBe('PUT');
    expect(chamada.request.body).toEqual({ fixada: true });
    chamada.flush(postagem(true, true, true));
    fixture.detectChanges();

    const botao = (fixture.nativeElement as HTMLElement).querySelector('jc-botao[variante="secundario"]');
    expect(botao?.textContent).toContain('Desafixar');
  });

  it('exclui e volta para o fórum', () => {
    http.expectOne(URL_POSTAGEM).flush(postagem(true));
    fixture.detectChanges();
    responderComentarios();

    fixture.componentInstance.excluir();
    const chamada = http.expectOne(URL_POSTAGEM);
    expect(chamada.request.method).toBe('DELETE');
    chamada.flush(null, { status: 204, statusText: 'No Content' });

    expect(router.navigate).toHaveBeenCalledWith(['/aluno/comunidade']);
  });
});

import { signal } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';

import { FotoDePerfilService } from '../../../../nucleo/foto-de-perfil-service';
import { ComentarioDaPostagem } from '../../../../nucleo/modelos';
import { ComentariosDaPostagem } from './comentarios-da-postagem';

const URL = 'http://localhost:8080/api/comunidade/postagens/p1/comentarios';

function comentario(id: string, conteudo: string, nomeAutor: string, podeExcluir = false): ComentarioDaPostagem {
  return {
    id,
    postagemId: 'p1',
    autorId: 'autor-' + id,
    nomeAutor,
    conteudo,
    publicadoEm: new Date().toISOString(),
    podeExcluir,
  };
}

describe('ComentariosDaPostagem', () => {
  let fixture: ComponentFixture<ComentariosDaPostagem>;
  let componente: ComentariosDaPostagem;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        // Os avatares tem os proprios testes; aqui ninguem tem foto, sem pedido extra.
        { provide: FotoDePerfilService, useValue: { foto: () => signal(null) } },
      ],
    });
    http = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(ComentariosDaPostagem);
    componente = fixture.componentInstance;
    fixture.componentRef.setInput('postagemId', 'p1');
    fixture.detectChanges();
  });

  afterEach(() => http.verify());

  function tela(): HTMLElement {
    return fixture.nativeElement as HTMLElement;
  }

  it('mostra os comentários na ordem do servidor, com autor e contagem', () => {
    http.expectOne(URL).flush([comentario('c1', 'Primeiro', 'Ana Souza'), comentario('c2', 'Segundo', 'Bruno Lima')]);
    fixture.detectChanges();

    const textos = Array.from(tela().querySelectorAll('.comentarios__texto')).map((t) => t.textContent);
    expect(textos).toEqual(['Primeiro', 'Segundo']);
    expect(tela().querySelector('.comentarios__autor')?.textContent).toContain('Ana Souza');
    expect(tela().querySelector('.comentarios__titulo')?.textContent).toContain('Comentários (2)');
    expect(tela().querySelector('.comentarios__quando')?.textContent).toContain('agora');
  });

  it('só deixa comentar com texto e até 500 caracteres sem as pontas', () => {
    http.expectOne(URL).flush([]);

    expect(componente.podeComentar()).toBeFalse();

    componente.texto.set('   ');
    expect(componente.podeComentar()).toBeFalse();

    componente.texto.set('a'.repeat(500));
    expect(componente.podeComentar()).toBeTrue();

    componente.texto.set('a'.repeat(501));
    expect(componente.podeComentar()).toBeFalse();

    // Espacos nas pontas nao contam, como no servidor.
    componente.texto.set('  ' + 'a'.repeat(500) + '  ');
    expect(componente.podeComentar()).toBeTrue();
  });

  it('envia, põe o comentário no fim da lista e limpa o campo', () => {
    http.expectOne(URL).flush([comentario('c1', 'Primeiro', 'Ana Souza')]);
    componente.texto.set('  Boa pergunta!  ');

    componente.comentar();

    const chamada = http.expectOne(URL);
    expect(chamada.request.method).toBe('POST');
    expect(chamada.request.body).toEqual({ conteudo: 'Boa pergunta!' });
    chamada.flush(comentario('c2', 'Boa pergunta!', 'Bruno Lima'));
    fixture.detectChanges();

    expect(componente.comentarios().map((c) => c.id)).toEqual(['c1', 'c2']);
    expect(componente.texto()).toBe('');
  });

  it('mostra a recusa do servidor e mantém o texto para corrigir', () => {
    http.expectOne(URL).flush([]);
    componente.texto.set('Oi');

    componente.comentar();
    http.expectOne(URL).flush({ detail: 'Postagem nao encontrada.' }, { status: 404, statusText: 'Not Found' });
    fixture.detectChanges();

    expect(componente.erro()).toBe('Postagem nao encontrada.');
    expect(componente.texto()).toBe('Oi');
    expect(componente.podeComentar()).toBeTrue();
  });

  it('mostra Excluir só nos comentários que o servidor liberou', () => {
    http.expectOne(URL).flush([
      comentario('c1', 'Meu', 'Ana Souza', true),
      comentario('c2', 'De outro', 'Bruno Lima', false),
    ]);
    fixture.detectChanges();

    const itens = tela().querySelectorAll('.comentarios__item');
    expect(itens[0].querySelector('.comentarios__excluir')).not.toBeNull();
    expect(itens[1].querySelector('.comentarios__excluir')).toBeNull();
  });

  it('exclui depois de confirmar e tira o comentário da lista', () => {
    const meu = comentario('c1', 'Meu', 'Ana Souza', true);
    http.expectOne(URL).flush([meu, comentario('c2', 'Outro', 'Bruno Lima')]);
    componente.paraExcluir.set(meu);

    componente.excluir();

    const chamada = http.expectOne('http://localhost:8080/api/comunidade/comentarios/c1');
    expect(chamada.request.method).toBe('DELETE');
    chamada.flush(null, { status: 204, statusText: 'No Content' });

    expect(componente.comentarios().map((c) => c.id)).toEqual(['c2']);
    expect(componente.paraExcluir()).toBeNull();
  });

  it('se o servidor recusa a exclusão, o comentário fica e o erro aparece', () => {
    const outro = comentario('c2', 'Outro', 'Bruno Lima', true);
    http.expectOne(URL).flush([outro]);
    componente.paraExcluir.set(outro);

    componente.excluir();
    http.expectOne('http://localhost:8080/api/comunidade/comentarios/c2').flush(
      { detail: 'So o autor ou um professor exclui este comentario.' },
      { status: 403, statusText: 'Forbidden' },
    );

    expect(componente.comentarios().length).toBe(1);
    expect(componente.erro()).toContain('So o autor');
  });
});

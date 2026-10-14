import { signal } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';

import { FotoDePerfilService } from '../../nucleo/foto-de-perfil-service';
import { Avatar } from './avatar';

/** O servico de verdade e testado a parte; aqui so interessa o que o avatar desenha. */
class FotosFalsas {
  readonly fotos = new Map<string, string | null>();

  foto(usuarioId: string) {
    return signal(this.fotos.get(usuarioId) ?? null);
  }
}

describe('Avatar', () => {
  let fixture: ComponentFixture<Avatar>;
  let fotos: FotosFalsas;

  beforeEach(() => {
    fotos = new FotosFalsas();
    TestBed.configureTestingModule({ providers: [{ provide: FotoDePerfilService, useValue: fotos }] });
    fixture = TestBed.createComponent(Avatar);
  });

  function elemento(): HTMLElement {
    return fixture.nativeElement as HTMLElement;
  }

  it('sem foto, mostra as iniciais', () => {
    fixture.componentRef.setInput('usuarioId', 'u1');
    fixture.componentRef.setInput('nome', 'Ana Beatriz Souza');
    fixture.detectChanges();

    expect(elemento().textContent?.trim()).toBe('AS');
    expect(elemento().querySelector('img')).toBeNull();
  });

  it('com foto, mostra a imagem no lugar das iniciais', () => {
    fotos.fotos.set('u1', 'blob:foto-da-ana');
    fixture.componentRef.setInput('usuarioId', 'u1');
    fixture.componentRef.setInput('nome', 'Ana Souza');
    fixture.detectChanges();

    expect(elemento().querySelector('img')?.getAttribute('src')).toBe('blob:foto-da-ana');
    expect(elemento().textContent?.trim()).toBe('');
  });

  it('sem id, nem tenta a foto', () => {
    fixture.componentRef.setInput('nome', 'Professor');
    fixture.detectChanges();

    expect(elemento().textContent?.trim()).toBe('P');
  });

  it('é decorativo para leitor de tela e usa o roxo do professor', () => {
    fixture.componentRef.setInput('nome', 'Carla Mendes');
    fixture.componentRef.setInput('cor', 'professor');
    fixture.detectChanges();

    expect(elemento().getAttribute('aria-hidden')).toBe('true');
    expect(elemento().classList).toContain('jc-avatar--professor');
  });
});

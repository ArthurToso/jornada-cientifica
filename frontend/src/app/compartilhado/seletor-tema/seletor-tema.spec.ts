import { TestBed } from '@angular/core/testing';

import { TemaService } from '../../nucleo/tema-service';
import { SeletorTema } from './seletor-tema';

describe('SeletorTema', () => {
  afterEach(() => {
    localStorage.removeItem('jc-tema');
    document.documentElement.removeAttribute('data-tema');
  });

  it('marca a lua como ativa no escuro e troca para o claro ao clicar no sol', () => {
    TestBed.inject(TemaService).escolher('escuro');
    const fixture = TestBed.createComponent(SeletorTema);
    fixture.detectChanges();

    const sol: HTMLButtonElement = fixture.nativeElement.querySelector('[aria-label="Modo claro"]');
    const lua: HTMLButtonElement = fixture.nativeElement.querySelector('[aria-label="Modo escuro"]');

    expect(lua.getAttribute('aria-pressed')).toBe('true');
    expect(sol.getAttribute('aria-pressed')).toBe('false');

    sol.click();
    fixture.detectChanges();

    expect(sol.getAttribute('aria-pressed')).toBe('true');
    expect(lua.getAttribute('aria-pressed')).toBe('false');
    expect(document.documentElement.getAttribute('data-tema')).toBe('claro');
  });
});

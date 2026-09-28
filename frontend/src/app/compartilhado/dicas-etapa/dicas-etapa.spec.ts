import { ComponentFixture, TestBed } from '@angular/core/testing';

import { DicasEtapa } from './dicas-etapa';

describe('DicasEtapa', () => {
  function desenhar(dicas: string | null): ComponentFixture<DicasEtapa> {
    const fixture = TestBed.createComponent(DicasEtapa);
    fixture.componentRef.setInput('dicas', dicas);
    fixture.detectChanges();
    return fixture;
  }

  it('comeca fechado e abre com o texto configurado na etapa', () => {
    const fixture = desenhar('Diga o que foi feito, com o que e em que contexto.');
    const raiz: HTMLElement = fixture.nativeElement;
    const gatilho: HTMLButtonElement = raiz.querySelector('.jc-dicas__gatilho')!;

    expect(gatilho.textContent).toContain('Dicas para esta produção');
    // Fechadas, o texto nem chega ao DOM.
    expect(raiz.querySelector('.jc-dicas__texto')).toBeNull();
    expect(gatilho.getAttribute('aria-expanded')).toBe('false');

    gatilho.click();
    fixture.detectChanges();

    const texto = raiz.querySelector('.jc-dicas__texto')!;
    expect(gatilho.getAttribute('aria-expanded')).toBe('true');
    expect(gatilho.getAttribute('aria-controls')).toBe(texto.id);
    expect(texto.textContent).toContain('Diga o que foi feito, com o que e em que contexto.');
  });

  it('nao desenha nada quando a etapa nao tem dicas', () => {
    const fixture = desenhar(null);

    expect(fixture.componentInstance.temDicas()).toBeFalse();
    expect(fixture.nativeElement.querySelector('.jc-dicas')).toBeNull();
  });

  it('nao desenha nada quando as dicas vem em branco', () => {
    const fixture = desenhar('   ');

    expect(fixture.componentInstance.temDicas()).toBeFalse();
    expect(fixture.nativeElement.querySelector('.jc-dicas')).toBeNull();
  });

  it('troca o texto quando a etapa muda, sem fechar', () => {
    const fixture = desenhar('Diga o que foi feito.');
    fixture.componentInstance.alternar();
    fixture.detectChanges();

    fixture.componentRef.setInput('dicas', 'Comece pelo contexto amplo e feche no seu problema.');
    fixture.detectChanges();

    expect(fixture.nativeElement.querySelector('.jc-dicas__texto').textContent).toContain(
      'Comece pelo contexto amplo e feche no seu problema.',
    );
  });

  it('duas instancias na mesma pagina nao dividem o id do aria-controls', () => {
    const primeira = desenhar('Uma.');
    const segunda = desenhar('Outra.');

    expect(primeira.componentInstance.idDoTexto).not.toBe(segunda.componentInstance.idDoTexto);
  });
});

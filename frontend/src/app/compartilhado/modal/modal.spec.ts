import { TestBed } from '@angular/core/testing';

import { Modal } from './modal';

describe('Modal', () => {
  function montar() {
    const fixture = TestBed.createComponent(Modal);
    fixture.componentRef.setInput('titulo', 'Excluir este anexo?');
    fixture.detectChanges();
    let fechou = 0;
    fixture.componentInstance.fechar.subscribe(() => fechou++);
    return { fixture, vezesQueFechou: () => fechou };
  }

  it('liga o titulo ao dialogo pelo aria-labelledby', () => {
    const { fixture } = montar();
    const caixa: HTMLElement = fixture.nativeElement.querySelector('[role="dialog"]');
    const titulo: HTMLElement = fixture.nativeElement.querySelector('h2');

    expect(caixa.getAttribute('aria-labelledby')).toBe(titulo.id);
    expect(titulo.textContent).toContain('Excluir este anexo?');
  });

  it('pede para fechar no clique do veu e no Esc', () => {
    const { fixture, vezesQueFechou } = montar();

    fixture.nativeElement.querySelector('.jc-modal__veu').click();
    document.dispatchEvent(new KeyboardEvent('keydown', { key: 'Escape' }));

    expect(vezesQueFechou()).toBe(2);
  });

  it('leva o foco para dentro do modal ao abrir', () => {
    const { fixture } = montar();
    const caixa: HTMLElement = fixture.nativeElement.querySelector('[role="dialog"]');
    expect(document.activeElement).toBe(caixa);
  });
});

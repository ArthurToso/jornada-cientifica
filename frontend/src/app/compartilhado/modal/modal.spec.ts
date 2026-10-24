import { Component } from '@angular/core';
import { TestBed } from '@angular/core/testing';

import { Modal } from './modal';

@Component({
  imports: [Modal],
  template: `<jc-modal titulo="Novo nível"><img topo alt="Medalha" /><p>corpo</p></jc-modal>`,
})
class ModalComTopo {}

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

  it('so usa o card roxo quando pedem a variante especial', () => {
    const { fixture } = montar();
    const caixa: HTMLElement = fixture.nativeElement.querySelector('[role="dialog"]');
    expect(caixa.classList).not.toContain('jc-modal--especial');

    fixture.componentRef.setInput('especial', true);
    fixture.detectChanges();

    expect(caixa.classList).toContain('jc-modal--especial');
  });

  it('desenha o slot topo antes do titulo, e o resto no corpo', () => {
    const fixture = TestBed.createComponent(ModalComTopo);
    fixture.detectChanges();
    const caixa: HTMLElement = fixture.nativeElement.querySelector('[role="dialog"]');

    expect(caixa.firstElementChild?.tagName).toBe('IMG');
    expect(caixa.querySelector('.jc-modal__corpo p')?.textContent).toBe('corpo');
  });

  it('leva o foco para dentro do modal ao abrir', () => {
    const { fixture } = montar();
    const caixa: HTMLElement = fixture.nativeElement.querySelector('[role="dialog"]');
    expect(document.activeElement).toBe(caixa);
  });
});

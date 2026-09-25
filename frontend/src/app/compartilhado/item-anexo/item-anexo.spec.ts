import { TestBed } from '@angular/core/testing';

import { ItemAnexo, tamanhoLegivel } from './item-anexo';

describe('tamanhoLegivel', () => {
  it('mostra KB inteiro abaixo de 1 MB e MB com uma casa acima', () => {
    expect(tamanhoLegivel(1536)).toBe('2 KB');
    expect(tamanhoLegivel(2.4 * 1024 * 1024)).toBe('2,4 MB');
  });
});

describe('ItemAnexo', () => {
  it('mostra nome e tamanho, e marca o erro so quando pedido', () => {
    const fixture = TestBed.createComponent(ItemAnexo);
    fixture.componentRef.setInput('nome', 'artigo.pdf');
    fixture.componentRef.setInput('tamanhoBytes', 2048);
    fixture.detectChanges();

    const caixa: HTMLElement = fixture.nativeElement.querySelector('.jc-item-anexo');
    expect(caixa.textContent).toContain('artigo.pdf');
    expect(caixa.textContent).toContain('2 KB');
    expect(caixa.classList).not.toContain('jc-item-anexo--erro');

    fixture.componentRef.setInput('erro', true);
    fixture.detectChanges();
    expect(caixa.classList).toContain('jc-item-anexo--erro');
  });
});

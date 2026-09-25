import { TestBed } from '@angular/core/testing';

import { Icone } from './icone';

describe('Icone', () => {
  it('desenha um svg decorativo no tamanho pedido', () => {
    const fixture = TestBed.createComponent(Icone);
    fixture.componentRef.setInput('nome', 'cadeado');
    fixture.componentRef.setInput('tamanho', 16);
    fixture.detectChanges();

    const svg: SVGElement = fixture.nativeElement.querySelector('svg');
    expect(svg.getAttribute('aria-hidden')).toBe('true');
    expect(svg.getAttribute('width')).toBe('16');
    expect(svg.querySelectorAll('rect, path').length).toBeGreaterThan(0);
  });

  it('so a estrela e preenchida', () => {
    const fixture = TestBed.createComponent(Icone);
    fixture.componentRef.setInput('nome', 'estrela');
    fixture.detectChanges();
    const svg: SVGElement = fixture.nativeElement.querySelector('svg');
    expect(svg.classList).toContain('jc-icone--preenchido');

    fixture.componentRef.setInput('nome', 'check');
    fixture.detectChanges();
    expect(svg.classList).not.toContain('jc-icone--preenchido');
  });
});

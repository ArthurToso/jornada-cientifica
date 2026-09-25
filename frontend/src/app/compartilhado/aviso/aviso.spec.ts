import { TestBed } from '@angular/core/testing';

import { Aviso } from './aviso';

describe('Aviso', () => {
  it('erro interrompe o leitor de tela (alert); os outros tipos sao status', () => {
    const fixture = TestBed.createComponent(Aviso);
    fixture.componentRef.setInput('tipo', 'erro');
    fixture.detectChanges();
    const caixa: HTMLElement = fixture.nativeElement.querySelector('.jc-aviso');
    expect(caixa.getAttribute('role')).toBe('alert');

    fixture.componentRef.setInput('tipo', 'sucesso');
    fixture.detectChanges();
    expect(caixa.getAttribute('role')).toBe('status');
    expect(caixa.classList).toContain('jc-aviso--sucesso');
  });

  it('usa o icone do tipo, a menos que outro seja pedido', () => {
    const fixture = TestBed.createComponent(Aviso);
    fixture.componentRef.setInput('tipo', 'sucesso');
    fixture.detectChanges();
    expect(fixture.componentInstance.iconeDesenhado()).toBe('check');

    fixture.componentRef.setInput('icone', 'relogio');
    fixture.detectChanges();
    expect(fixture.componentInstance.iconeDesenhado()).toBe('relogio');
  });
});

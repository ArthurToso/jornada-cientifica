import { TestBed } from '@angular/core/testing';

import { CampoLinha } from './campo-linha';

describe('CampoLinha', () => {
  function montar(valor: string) {
    const fixture = TestBed.createComponent(CampoLinha);
    fixture.componentRef.setInput('valor', valor);
    fixture.componentRef.setInput('idCampo', 'email');
    fixture.componentRef.setInput('rotulo', 'E-mail institucional');
    fixture.detectChanges();
    return fixture;
  }

  it('liga o rotulo ao campo pelo id recebido', () => {
    const fixture = montar('');
    const rotulo: HTMLLabelElement = fixture.nativeElement.querySelector('label');
    const entrada: HTMLInputElement = fixture.nativeElement.querySelector('input');

    expect(entrada.id).toBe('email');
    expect(rotulo.getAttribute('for')).toBe('email');
  });

  it('mostra o valor recebido e devolve o que a pessoa digita', () => {
    const fixture = montar('ana@ufpr.br');
    const entrada: HTMLInputElement = fixture.nativeElement.querySelector('input');
    expect(entrada.value).toBe('ana@ufpr.br');

    entrada.value = 'bia@ufpr.br';
    entrada.dispatchEvent(new Event('input'));

    expect(fixture.componentInstance.valor()).toBe('bia@ufpr.br');
  });

  it('so desenha o icone quando ele e pedido', () => {
    const fixture = montar('');
    expect(fixture.nativeElement.querySelector('jc-icone')).toBeNull();

    fixture.componentRef.setInput('icone', 'email');
    fixture.detectChanges();
    expect(fixture.nativeElement.querySelector('jc-icone')).not.toBeNull();
  });
});

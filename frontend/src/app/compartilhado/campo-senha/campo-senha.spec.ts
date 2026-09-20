import { TestBed } from '@angular/core/testing';

import { CampoSenha } from './campo-senha';

describe('CampoSenha', () => {
  it('nasce escondendo a senha e alterna com o olho', () => {
    const fixture = TestBed.createComponent(CampoSenha);
    fixture.componentRef.setInput('valor', 'minha-senha');
    fixture.componentRef.setInput('idCampo', 'senha-atual');
    fixture.componentRef.setInput('rotulo', 'Senha atual');
    fixture.detectChanges();

    const entrada: HTMLInputElement = fixture.nativeElement.querySelector('.jc-campo-senha__entrada');
    const olho: HTMLButtonElement = fixture.nativeElement.querySelector('.jc-campo-senha__olho');

    expect(entrada.type).toBe('password');
    expect(olho.getAttribute('aria-pressed')).toBe('false');
    expect(olho.getAttribute('aria-label')).toBe('Mostrar senha');

    olho.click();
    fixture.detectChanges();

    expect(entrada.type).toBe('text');
    expect(olho.getAttribute('aria-pressed')).toBe('true');
    expect(olho.getAttribute('aria-label')).toBe('Ocultar senha');
  });

  // Tres campos de senha na mesma tela: com id fixo, todo rotulo apontaria para o primeiro.
  it('usa o id recebido no input e no for do rotulo', () => {
    const fixture = TestBed.createComponent(CampoSenha);
    fixture.componentRef.setInput('valor', '');
    fixture.componentRef.setInput('idCampo', 'nova-senha');
    fixture.componentRef.setInput('rotulo', 'Nova senha');
    fixture.detectChanges();

    const entrada: HTMLInputElement = fixture.nativeElement.querySelector('.jc-campo-senha__entrada');
    const rotulo: HTMLLabelElement = fixture.nativeElement.querySelector('.jc-campo-senha__rotulo');

    expect(entrada.id).toBe('nova-senha');
    expect(rotulo.getAttribute('for')).toBe('nova-senha');
  });
});

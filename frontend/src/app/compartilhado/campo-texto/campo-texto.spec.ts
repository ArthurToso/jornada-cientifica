import { TestBed } from '@angular/core/testing';

import { CampoTexto } from './campo-texto';

describe('CampoTexto', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({ imports: [CampoTexto] }).compileComponents();
  });

  function montar(valor: string, minimo: number | null, maximo: number | null) {
    const fixture = TestBed.createComponent(CampoTexto);
    fixture.componentRef.setInput('valor', valor);
    fixture.componentRef.setInput('minimo', minimo);
    fixture.componentRef.setInput('maximo', maximo);
    fixture.detectChanges();
    return fixture.componentInstance;
  }

  it('conta os caracteres ignorando espacos nas pontas', () => {
    const campo = montar('  titulo  ', null, 200);

    expect(campo.quantidade()).toBe(6);
  });

  it('mostra o contador no formato atual/maximo', () => {
    const campo = montar('abc', 10, 200);

    expect(campo.textoDoContador()).toBe('3/200');
  });

  it('acusa texto abaixo do minimo configurado na etapa', () => {
    const campo = montar('curto', 10, 200);

    expect(campo.foraDoLimite()).toBeTrue();
    expect(campo.mensagemDeLimite()).toBe('Mínimo de 10 caracteres.');
  });

  it('acusa texto acima do maximo configurado na etapa', () => {
    const campo = montar('x'.repeat(201), 10, 200);

    expect(campo.foraDoLimite()).toBeTrue();
    expect(campo.mensagemDeLimite()).toBe('Máximo de 200 caracteres.');
  });

  it('nao reclama de campo vazio: quem bloqueia o envio e a tela', () => {
    const campo = montar('', 10, 200);

    expect(campo.foraDoLimite()).toBeFalse();
  });

  it('vira folha so quando pedido, para texto longo', () => {
    const fixture = TestBed.createComponent(CampoTexto);
    fixture.componentRef.setInput('valor', '');
    fixture.detectChanges();
    const campo: HTMLTextAreaElement = fixture.nativeElement.querySelector('textarea');
    expect(campo.classList).not.toContain('jc-campo__entrada--folha');

    fixture.componentRef.setInput('folha', true);
    fixture.detectChanges();
    expect(campo.classList).toContain('jc-campo__entrada--folha');
  });

  it('liga o rotulo ao textarea pelo id; sem idCampo usa o padrao', () => {
    const fixture = TestBed.createComponent(CampoTexto);
    fixture.componentRef.setInput('valor', '');
    fixture.componentRef.setInput('rotulo', 'Dicas');
    fixture.detectChanges();
    const tela = fixture.nativeElement as HTMLElement;
    expect(tela.querySelector('textarea')?.id).toBe('campo-texto');
    expect(tela.querySelector('label')?.getAttribute('for')).toBe('campo-texto');

    fixture.componentRef.setInput('idCampo', 'dicas-da-etapa-1');
    fixture.detectChanges();
    expect(tela.querySelector('textarea')?.id).toBe('dicas-da-etapa-1');
    expect(tela.querySelector('label')?.getAttribute('for')).toBe('dicas-da-etapa-1');
  });
});

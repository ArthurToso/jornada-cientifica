import { TestBed } from '@angular/core/testing';

import { TemaService } from './tema-service';

describe('TemaService', () => {
  let service: TemaService;

  beforeEach(() => {
    localStorage.removeItem('jc-tema');
    document.documentElement.removeAttribute('data-tema');
    service = TestBed.inject(TemaService);
  });

  afterEach(() => {
    localStorage.removeItem('jc-tema');
    document.documentElement.removeAttribute('data-tema');
  });

  it('aplica o tema claro quando ele esta salvo', () => {
    localStorage.setItem('jc-tema', 'claro');

    service.aplicarTemaSalvo();

    expect(service.tema()).toBe('claro');
    expect(document.documentElement.getAttribute('data-tema')).toBe('claro');
  });

  it('comeca no escuro quando nao ha tema salvo', () => {
    service.aplicarTemaSalvo();

    expect(service.tema()).toBe('escuro');
    expect(document.documentElement.getAttribute('data-tema')).toBe('escuro');
  });

  it('comeca no escuro quando o valor salvo e desconhecido', () => {
    localStorage.setItem('jc-tema', 'azul');

    service.aplicarTemaSalvo();

    expect(service.tema()).toBe('escuro');
  });

  it('escolher troca o atributo do html e salva a preferencia', () => {
    service.aplicarTemaSalvo();

    service.escolher('claro');

    expect(document.documentElement.getAttribute('data-tema')).toBe('claro');
    expect(localStorage.getItem('jc-tema')).toBe('claro');
  });

  // Navegacao privada ou armazenamento bloqueado: o navegador lanca na leitura e na escrita.
  it('sem localStorage, abre no escuro e continua trocando o tema na sessao', () => {
    spyOn(Storage.prototype, 'getItem').and.throwError('bloqueado');
    spyOn(Storage.prototype, 'setItem').and.throwError('bloqueado');

    service.aplicarTemaSalvo();
    expect(service.tema()).toBe('escuro');

    service.escolher('claro');
    expect(service.tema()).toBe('claro');
    expect(document.documentElement.getAttribute('data-tema')).toBe('claro');
  });
});

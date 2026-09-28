import { digitosNacionais, mascararTelefone, telefoneValido } from './telefone';

describe('telefone de WhatsApp', () => {
  it('formata aos poucos enquanto se digita', () => {
    expect(mascararTelefone('')).toBe('');
    expect(mascararTelefone('4')).toBe('+55 (4');
    expect(mascararTelefone('41')).toBe('+55 (41) ');
    expect(mascararTelefone('41999')).toBe('+55 (41) 999');
    expect(mascararTelefone('41999998888')).toBe('+55 (41) 99999-8888');
  });

  it('formata o fixo com 4 + 4', () => {
    expect(mascararTelefone('4133334444')).toBe('+55 (41) 3333-4444');
  });

  /** O caso que quebraria sem tirar o prefixo: o campo ja mascarado recebe mais um digito. */
  it('nao le o +55 da propria mascara como DDD', () => {
    expect(mascararTelefone('+55 (4' + '1')).toBe('+55 (41) ');
    expect(digitosNacionais('+55 (41) 99999-8888')).toBe('41999998888');
  });

  it('aceita o numero colado com ou sem o 55 e para em 11 digitos', () => {
    expect(mascararTelefone('5541999998888')).toBe('+55 (41) 99999-8888');
    expect(digitosNacionais('41999998888777')).toBe('41999998888');
  });

  it('valida com a mesma regra do servidor', () => {
    expect(telefoneValido('+55 (41) 99999-8888')).toBeTrue();
    expect(telefoneValido('+55 (41) 3333-4444')).toBeTrue();
    expect(telefoneValido('99999-8888')).toBeFalse();
    expect(telefoneValido('(01) 99999-8888')).toBeFalse();
    expect(telefoneValido('(41) 89999-8888')).toBeFalse();
  });
});

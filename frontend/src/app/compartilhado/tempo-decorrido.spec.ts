import { tempoDecorrido } from './tempo-decorrido';

describe('tempoDecorrido', () => {
  const agora = new Date('2026-09-25T15:00:00Z');

  function antes(milissegundos: number): string {
    return new Date(agora.getTime() - milissegundos).toISOString();
  }

  it('diz agora no primeiro minuto', () => {
    expect(tempoDecorrido(antes(59 * 1000), agora)).toBe('agora');
  });

  it('conta minutos, horas e dias, com singular e plural', () => {
    expect(tempoDecorrido(antes(60 * 1000), agora)).toBe('há 1 minuto');
    expect(tempoDecorrido(antes(59 * 60 * 1000), agora)).toBe('há 59 minutos');
    expect(tempoDecorrido(antes(60 * 60 * 1000), agora)).toBe('há 1 hora');
    expect(tempoDecorrido(antes(23 * 60 * 60 * 1000), agora)).toBe('há 23 horas');
    expect(tempoDecorrido(antes(24 * 60 * 60 * 1000), agora)).toBe('há 1 dia');
    expect(tempoDecorrido(antes(6 * 24 * 60 * 60 * 1000), agora)).toBe('há 6 dias');
  });

  it('passados 7 dias mostra a data', () => {
    expect(tempoDecorrido('2026-09-10T15:00:00Z', agora)).toBe('10/09/2026');
  });
});

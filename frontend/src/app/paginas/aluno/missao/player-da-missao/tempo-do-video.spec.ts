import { formatarTempoDoVideo } from './tempo-do-video';

describe('formatarTempoDoVideo', () => {
  it('escreve minutos e segundos com dois digitos', () => {
    expect(formatarTempoDoVideo(0)).toBe('0:00');
    expect(formatarTempoDoVideo(7)).toBe('0:07');
    expect(formatarTempoDoVideo(35)).toBe('0:35');
    expect(formatarTempoDoVideo(70)).toBe('1:10');
  });

  it('arredonda para baixo', () => {
    expect(formatarTempoDoVideo(34.97)).toBe('0:34');
  });

  it('duracao ainda desconhecida vira 0:00', () => {
    expect(formatarTempoDoVideo(Number.NaN)).toBe('0:00');
    expect(formatarTempoDoVideo(Number.POSITIVE_INFINITY)).toBe('0:00');
  });
});

import { videoDaMissao } from './video-da-missao';

describe('videoDaMissao', () => {
  it('monta o video e a capa pela ordem da fase, sem arquivo de legenda', () => {
    expect(videoDaMissao(3)).toEqual({
      video: 'videos/missao-fase-3.mp4',
      capa: 'videos/missao-fase-3.jpg',
      final: false,
    });
  });

  it('cada fase aponta para o proprio trecho', () => {
    expect(videoDaMissao(1).video).toBe('videos/missao-fase-1.mp4');
    expect(videoDaMissao(5).video).toBe('videos/missao-fase-5.mp4');
  });

  it('so o ultimo trecho e o final', () => {
    expect(videoDaMissao(1).final).toBeFalse();
    expect(videoDaMissao(4).final).toBeFalse();
    expect(videoDaMissao(5).final).toBeTrue();
  });
});

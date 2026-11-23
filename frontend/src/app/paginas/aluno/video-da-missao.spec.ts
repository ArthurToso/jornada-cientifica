import { videoDaMissao } from './video-da-missao';

describe('videoDaMissao', () => {
  it('monta os tres arquivos pela ordem da fase', () => {
    expect(videoDaMissao(3)).toEqual({
      video: 'videos/missao-fase-3.mp4',
      legenda: 'videos/missao-fase-3.vtt',
      capa: 'videos/missao-fase-3.png',
    });
  });

  it('cada fase aponta para o proprio trecho', () => {
    expect(videoDaMissao(1).video).toBe('videos/missao-fase-1.mp4');
    expect(videoDaMissao(5).video).toBe('videos/missao-fase-5.mp4');
  });
});

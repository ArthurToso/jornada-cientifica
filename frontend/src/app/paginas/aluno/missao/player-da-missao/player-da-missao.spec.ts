import { ComponentFixture, TestBed } from '@angular/core/testing';

import { PlayerDaMissao } from './player-da-missao';
import { videoDaMissao } from '../../video-da-missao';

// O navegador do teste nao tem o arquivo do video, entao os eventos do <video> (play,
// ended, loadedmetadata...) sao disparados a mao: o que se testa e como o player
// reage a cada um, que e o codigo deste componente. play() e trocado por um espiao,
// porque o de verdade tentaria baixar o arquivo.
describe('PlayerDaMissao', () => {
  let fixture: ComponentFixture<PlayerDaMissao>;
  let tela: HTMLElement;

  function abrir(ordem: number): void {
    fixture = TestBed.createComponent(PlayerDaMissao);
    fixture.componentRef.setInput('video', videoDaMissao(ordem));
    fixture.componentRef.setInput('capitulo', ordem);
    fixture.detectChanges();
    tela = fixture.nativeElement as HTMLElement;
  }

  function video(): HTMLVideoElement {
    return tela.querySelector('video') as HTMLVideoElement;
  }

  function disparar(evento: string): void {
    video().dispatchEvent(new Event(evento));
    fixture.detectChanges();
  }

  function botao(rotulo: string): HTMLButtonElement | null {
    return tela.querySelector(`button[aria-label="${rotulo}"]`);
  }

  beforeEach(async () => {
    await TestBed.configureTestingModule({ imports: [PlayerDaMissao] }).compileComponents();
  });

  it('abre na capa, com o botao grande de assistir e o capitulo na faixa', () => {
    abrir(2);

    expect(botao('Assistir à missão')).not.toBeNull();
    expect(tela.textContent).toContain('Transmissão da nave · Capítulo 2');
    expect(tela.textContent).toContain('legenda no próprio vídeo');
    expect(tela.querySelector('.jc-monitor--final')).toBeNull();
  });

  it('o ultimo trecho fica roxo e se chama missao final', () => {
    abrir(5);

    expect(tela.querySelector('.jc-monitor--final')).not.toBeNull();
    expect(botao('Assistir à missão final')).not.toBeNull();
    expect(tela.textContent).toContain('Transmissão final · Capítulo 5');
  });

  it('o botao grande manda o video tocar', () => {
    abrir(1);
    const tocar = spyOn(video(), 'play').and.resolveTo();

    botao('Assistir à missão')?.click();

    expect(tocar).toHaveBeenCalled();
  });

  it('tocando, a capa some e o botao da barra vira Pausar', () => {
    abrir(1);

    disparar('play');

    expect(fixture.componentInstance.estado()).toBe('TOCANDO');
    expect(botao('Assistir à missão')).toBeNull();
    expect(botao('Pausar')).not.toBeNull();
  });

  it('mostra a duracao quando o navegador le o arquivo', () => {
    abrir(1);
    spyOnProperty(video(), 'duration', 'get').and.returnValue(35);

    disparar('loadedmetadata');

    expect(tela.textContent).toContain('0:00 / 0:35');
    expect(tela.textContent).toContain('Assistir à missão · 0:35');
  });

  it('pausado no meio, fica em PAUSADO', () => {
    abrir(1);
    disparar('play');

    disparar('pause');

    expect(fixture.componentInstance.estado()).toBe('PAUSADO');
    expect(botao('Reproduzir')).not.toBeNull();
  });

  // No fim do trecho o navegador dispara pause e depois ended; o pause do fim nao
  // pode deixar a tela em PAUSADO.
  it('no fim, mostra so Assistir de novo, sem botao para a producao', () => {
    abrir(3);
    disparar('play');
    spyOnProperty(video(), 'ended', 'get').and.returnValue(true);

    disparar('pause');
    expect(fixture.componentInstance.estado()).not.toBe('PAUSADO');
    disparar('ended');

    expect(fixture.componentInstance.estado()).toBe('FIM');
    expect(tela.textContent).toContain('Fim do capítulo 3');
    expect(tela.textContent).toContain('Assistir de novo');
    expect(tela.querySelector('.jc-monitor__sobreposicao--fim .jc-botao--primario')).toBeNull();
  });

  it('Assistir de novo volta ao comeco e toca', () => {
    abrir(1);
    const tocar = spyOn(video(), 'play').and.resolveTo();
    disparar('ended');

    fixture.componentInstance.assistirDeNovo();

    expect(video().currentTime).toBe(0);
    expect(tocar).toHaveBeenCalled();
  });

  it('o botao de som liga e desliga o som', () => {
    abrir(1);

    botao('Tirar o som')?.click();
    fixture.detectChanges();

    expect(video().muted).toBeTrue();
    expect(botao('Ligar o som')).not.toBeNull();
  });

  it('esperando dados, mostra que esta carregando (RF17)', () => {
    abrir(1);

    disparar('waiting');
    expect(tela.textContent).toContain('Carregando o vídeo…');

    disparar('playing');
    expect(tela.textContent).not.toContain('Carregando o vídeo…');
  });

  it('sem o arquivo, troca o player pelo aviso', () => {
    abrir(4);

    (tela.querySelector('video source') as HTMLSourceElement).dispatchEvent(new Event('error'));
    fixture.detectChanges();

    expect(tela.querySelector('video')).toBeNull();
    expect(tela.textContent).toContain('Não foi possível carregar o vídeo desta fase');
  });
});

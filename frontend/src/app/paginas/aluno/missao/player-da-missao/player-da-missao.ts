import {
  ChangeDetectionStrategy,
  Component,
  ElementRef,
  computed,
  input,
  signal,
  viewChild,
} from '@angular/core';

import { Botao } from '../../../../compartilhado/botao/botao';
import { Icone } from '../../../../compartilhado/icone/icone';
import { VideoDaMissao } from '../../video-da-missao';
import { formatarTempoDoVideo } from './tempo-do-video';

/**
 * Em que ponto o aluno esta do trecho. CAPA: ainda nao apertou o play (a capa e o
 * botao grande estao na frente). FIM: o trecho acabou (so "Assistir de novo").
 */
export type EstadoDoPlayer = 'CAPA' | 'TOCANDO' | 'PAUSADO' | 'FIM';

/**
 * O "monitor da nave" que toca o trecho do video narrativo da fase (JC0132, ADR-017
 * com a emenda de 30/11/2026). RF17, RF91.
 *
 * Os controles sao do sistema, e nao os do navegador (o <video> nao tem o atributo
 * controls): os nativos tem a cara de cada navegador e nao se deixam estilizar de
 * forma portavel. Por isso o componente comanda o <video> pelo codigo:
 *
 * - viewChild('elementoDoVideo') entrega o <video> da tela. O componente chama
 *   play(), pause() e muda currentTime e muted nele;
 * - o template escuta os eventos do proprio <video> (play, pause, ended,
 *   timeupdate...) e copia o que mudou para signals. A tela le so os signals: quem
 *   manda e o video, e o estado aqui so acompanha.
 *
 * A barra de progresso e um <input type="range">, e nao um desenho: o navegador ja da
 * o teclado (setas, Home, End) e o anuncio no leitor de tela.
 *
 * O video continua opcional: nada aqui avisa a tela de fora que o aluno assistiu.
 */
@Component({
  selector: 'jc-player-da-missao',
  imports: [Botao, Icone],
  templateUrl: './player-da-missao.html',
  styleUrl: './player-da-missao.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
  host: {
    // O navegador avisa no document quando entra ou sai da tela cheia, inclusive
    // quando o aluno sai pelo Esc, sem passar pelo nosso botao.
    '(document:fullscreenchange)': 'aoMudarTelaCheia()',
  },
})
export class PlayerDaMissao {
  readonly video = input.required<VideoDaMissao>();
  /** O numero do capitulo da historia: a ordem da fase. */
  readonly capitulo = input.required<number>();

  private readonly monitor = viewChild.required<ElementRef<HTMLElement>>('monitor');
  /**
   * Opcional porque some da tela quando o arquivo falha (o @if troca o player pelo
   * aviso). Quem usa confere se ele esta la antes.
   */
  private readonly elementoDoVideo = viewChild<ElementRef<HTMLVideoElement>>('elementoDoVideo');

  readonly estado = signal<EstadoDoPlayer>('CAPA');
  readonly comErro = signal(false);
  /** O video pediu mais dados e parou para esperar (rede lenta): RF17. */
  readonly carregando = signal(false);
  readonly tempoAtual = signal(0);
  readonly duracao = signal(0);
  readonly semSom = signal(false);
  readonly emTelaCheia = signal(false);

  readonly duracaoConhecida = computed(() => this.duracao() > 0);
  readonly duracaoEscrita = computed(() => formatarTempoDoVideo(this.duracao()));
  readonly textoDoTempo = computed(
    () => `${formatarTempoDoVideo(this.tempoAtual())} / ${this.duracaoEscrita()}`,
  );
  /** O que o leitor de tela diz sobre a barra, no lugar de "12.3". */
  readonly textoDaPosicao = computed(
    () => `${formatarTempoDoVideo(this.tempoAtual())} de ${this.duracaoEscrita()}`,
  );

  readonly percentualAssistido = computed(() => {
    const duracao = this.duracao();
    if (duracao <= 0) {
      return 0;
    }
    return (this.tempoAtual() / duracao) * 100;
  });

  /** Vai para a variavel --jc-progresso do CSS, que pinta a parte ja assistida da barra. */
  readonly larguraAssistida = computed(() => `${this.percentualAssistido()}%`);

  readonly rotuloDaFaixa = computed(() => {
    if (this.video().final) {
      return `Transmissão final · Capítulo ${this.capitulo()}`;
    }
    return `Transmissão da nave · Capítulo ${this.capitulo()}`;
  });

  readonly rotuloDoAssistir = computed(() => {
    if (this.video().final) {
      return 'Assistir à missão final';
    }
    return 'Assistir à missão';
  });

  /** "Assistir à missão · 0:35"; sem a duracao enquanto o navegador nao a conhece. */
  readonly textoDaPilula = computed(() => {
    if (!this.duracaoConhecida()) {
      return this.rotuloDoAssistir();
    }
    return `${this.rotuloDoAssistir()} · ${this.duracaoEscrita()}`;
  });

  /** "0:35 · legenda no próprio vídeo", no canto direito da faixa do monitor. */
  readonly informacaoDaFaixa = computed(() => {
    if (!this.duracaoConhecida()) {
      return 'legenda no próprio vídeo';
    }
    return `${this.duracaoEscrita()} · legenda no próprio vídeo`;
  });

  readonly rotuloDoBotaoPrincipal = computed(() => {
    const estado = this.estado();
    if (estado === 'TOCANDO') {
      return 'Pausar';
    }
    if (estado === 'FIM') {
      return 'Assistir de novo';
    }
    return 'Reproduzir';
  });

  readonly rotuloDoSom = computed(() => {
    if (this.semSom()) {
      return 'Ligar o som';
    }
    return 'Tirar o som';
  });

  readonly rotuloDaTelaCheia = computed(() => {
    if (this.emTelaCheia()) {
      return 'Sair da tela cheia';
    }
    return 'Tela cheia';
  });

  // --- Comandos do aluno ---

  tocar(): void {
    const video = this.videoNaTela();
    if (video === null) {
      return;
    }
    // play() devolve uma Promise, que rejeita quando o navegador nao consegue tocar
    // (arquivo que falta, formato nao aceito). Esse caso ja chega pelo evento error do
    // <source>, que troca o player pelo aviso; o catch so evita o "Uncaught (in
    // promise)" no console.
    video.play().catch(() => undefined);
  }

  pausar(): void {
    const video = this.videoNaTela();
    if (video === null) {
      return;
    }
    video.pause();
  }

  /** O botao redondo da barra: pausa, toca ou recomeca, conforme o estado. */
  acionarBotaoPrincipal(): void {
    const estado = this.estado();
    if (estado === 'TOCANDO') {
      this.pausar();
      return;
    }
    if (estado === 'FIM') {
      this.assistirDeNovo();
      return;
    }
    this.tocar();
  }

  assistirDeNovo(): void {
    const video = this.videoNaTela();
    if (video === null) {
      return;
    }
    video.currentTime = 0;
    this.tocar();
  }

  alternarSom(): void {
    const video = this.videoNaTela();
    if (video === null) {
      return;
    }
    video.muted = !video.muted;
    this.semSom.set(video.muted);
  }

  /** O aluno arrastou a barra (ou usou as setas nela): o video pula para aquele ponto. */
  aoMoverABarra(evento: Event): void {
    const video = this.videoNaTela();
    if (video === null) {
      return;
    }
    const barra = evento.target as HTMLInputElement;
    video.currentTime = Number(barra.value);
    this.tempoAtual.set(video.currentTime);
  }

  /**
   * A tela cheia e do monitor inteiro, e nao so do <video>: assim os controles do
   * sistema vao junto. Um <video> sozinho em tela cheia ficaria sem controle nenhum,
   * porque ele nao tem o atributo controls.
   */
  alternarTelaCheia(): void {
    if (document.fullscreenElement !== null) {
      document.exitFullscreen().catch(() => undefined);
      return;
    }
    // Rejeita se o navegador negar (ex.: dentro de um iframe sem permissao). Nesse
    // caso o player so continua no tamanho normal.
    this.monitor().nativeElement.requestFullscreen().catch(() => undefined);
  }

  aoMudarTelaCheia(): void {
    this.emTelaCheia.set(document.fullscreenElement === this.monitor().nativeElement);
  }

  // --- Eventos do <video> ---

  /** loadedmetadata: o navegador leu o comeco do arquivo e ja sabe a duracao. */
  aoLerDuracao(): void {
    const video = this.videoNaTela();
    if (video === null) {
      return;
    }
    this.duracao.set(video.duration);
  }

  /** timeupdate: dispara umas quatro vezes por segundo enquanto o video toca. */
  aoAvancar(): void {
    const video = this.videoNaTela();
    if (video === null) {
      return;
    }
    this.tempoAtual.set(video.currentTime);
  }

  aoComecarATocar(): void {
    this.estado.set('TOCANDO');
  }

  /**
   * Quando o trecho chega ao fim, o navegador dispara pause e, logo depois, ended.
   * Nesse pause o video ja esta com ended = true; ignorar esse caso evita que a tela
   * passe um instante por PAUSADO antes de chegar a FIM.
   */
  aoPausar(): void {
    const video = this.videoNaTela();
    if (video !== null && video.ended) {
      return;
    }
    this.estado.set('PAUSADO');
  }

  aoTerminar(): void {
    this.estado.set('FIM');
    this.carregando.set(false);
  }

  /** waiting: o video parou porque os dados ainda nao chegaram. */
  aoEsperarDados(): void {
    this.carregando.set(true);
  }

  /** playing: os dados chegaram e o video voltou a andar. */
  aoReceberDados(): void {
    this.carregando.set(false);
  }

  /**
   * Chamado pelo evento error do <source> e do <video>: quando o arquivo falta (404)
   * ou o formato nao e aceito, quem dispara e o <source>; o <video> so dispara quando
   * o arquivo vem e nao decodifica. Por isso o template escuta os dois.
   */
  aoFalhar(): void {
    this.comErro.set(true);
    this.carregando.set(false);
  }

  private videoNaTela(): HTMLVideoElement | null {
    const referencia = this.elementoDoVideo();
    if (referencia === undefined) {
      return null;
    }
    return referencia.nativeElement;
  }
}

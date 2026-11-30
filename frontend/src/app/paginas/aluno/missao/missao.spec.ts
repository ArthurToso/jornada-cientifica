import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { ActivatedRoute, Router, convertToParamMap, provideRouter } from '@angular/router';
import { of } from 'rxjs';

import { Missao } from './missao';
import { JornadaService } from '../../../nucleo/jornada-service';
import { DetalheFase, EstadoEtapa, EtapaNaFase } from '../../../nucleo/modelos';

function etapa(estado: EstadoEtapa): EtapaNaFase {
  return {
    id: 'e1',
    ordem: 1,
    nome: 'Título do Artigo',
    enunciado: 'Enunciado da etapa.',
    dicas: null,
    tipoProducao: 'TEXTO_CURTO',
    tamanhoMinimo: 10,
    tamanhoMaximo: 200,
    xpConclusao: 20,
    estado,
    desbloqueada: true,
  };
}

function fase(etapas: EtapaNaFase[], etapaAtualId: string | null, ordem = 1): DetalheFase {
  return {
    id: 'fase-1',
    ordem,
    nome: 'Aprendiz de Título',
    descricao: 'Descrição.',
    tempoEstimadoMinutos: 30,
    xpConclusao: 50,
    desbloqueada: true,
    orientacaoTexto: null,
    anexos: [],
    etapas,
    totalEtapas: etapas.length,
    etapasAprovadas: 0,
    etapaAtualId,
  };
}

describe('Missao', () => {
  let tela: Missao;
  let router: Router;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Missao],
      providers: [provideHttpClient(), provideRouter([])],
    }).compileComponents();

    tela = TestBed.createComponent(Missao).componentInstance;
    router = TestBed.inject(Router);
  });

  it('na fase em andamento, leva a producao', () => {
    const navegar = spyOn(router, 'navigate');
    tela.fase.set(fase([etapa('EM_ANDAMENTO')], 'e1'));

    tela.irParaEscrita();

    expect(tela.revisitando()).toBeFalse();
    expect(tela.rotuloDaEscrita()).toBe('Escrever Título do Artigo');
    expect(navegar.calls.mostRecent().args[0]).toContain('escrita');
  });

  // Na revisita, a missao nao pode abrir a escrita de uma etapa aprovada: o reenvio
  // passa pelo "Editar" da tela de resultado, que avisa que a etapa volta para analise.
  it('na revisita, leva ao resultado em vez da escrita', () => {
    const navegar = spyOn(router, 'navigate');
    tela.fase.set(fase([etapa('APROVADA')], null));

    tela.irParaEscrita();

    expect(tela.revisitando()).toBeTrue();
    expect(tela.rotuloDaEscrita()).toBe('Ver Título do Artigo e feedback');
    expect(navegar.calls.mostRecent().args[0]).toContain('resultado');
    expect(navegar.calls.mostRecent().args[0]).not.toContain('escrita');
  });

  it('com a missao ligada, o stepper comeca por Assistir a missao', () => {
    tela.missaoHabilitada.set(true);
    tela.fase.set(fase([etapa('NAO_INICIADA')], 'e1'));

    expect(tela.passos().length).toBe(3);
    expect(tela.passos()[0].rotulo).toBe('Assistir à missão');
  });
});

// JC0128: com a chave desligada, a rota da missao continua existindo, mas devolve o
// aluno para a introducao da fase em vez de mostrar o palco vazio.
describe('Missao, chave da missao', () => {
  let router: Router;
  let jornada: JornadaService;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Missao],
      providers: [
        provideHttpClient(),
        provideRouter([]),
        {
          provide: ActivatedRoute,
          useValue: { snapshot: { paramMap: convertToParamMap({ faseId: 'fase-1' }) } },
        },
      ],
    }).compileComponents();

    router = TestBed.inject(Router);
    jornada = TestBed.inject(JornadaService);
  });

  it('desligada, volta para a introducao da fase sem carregar a missao', () => {
    const navegar = spyOn(router, 'navigate').and.resolveTo(true);
    const carregar = spyOn(jornada, 'obterDetalheDaFase');
    const fixture = TestBed.createComponent(Missao);
    fixture.componentInstance.missaoHabilitada.set(false);

    fixture.detectChanges();

    expect(navegar).toHaveBeenCalledWith(['/aluno/fases', 'fase-1']);
    expect(carregar).not.toHaveBeenCalled();
  });

  it('ligada, carrega a missao e fica na tela', () => {
    const navegar = spyOn(router, 'navigate').and.resolveTo(true);
    spyOn(jornada, 'obterDetalheDaFase').and.returnValue(of(fase([etapa('NAO_INICIADA')], 'e1')));
    const fixture = TestBed.createComponent(Missao);
    fixture.componentInstance.missaoHabilitada.set(true);

    fixture.detectChanges();

    expect(navegar).not.toHaveBeenCalled();
    expect(fixture.componentInstance.fase()?.id).toBe('fase-1');
  });
});

// JC0131 (ADR-017): a missao e o trecho do video narrativo da fase, opcional.
describe('Missao, video da fase', () => {
  let jornada: JornadaService;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Missao],
      providers: [
        provideHttpClient(),
        provideRouter([]),
        {
          provide: ActivatedRoute,
          useValue: { snapshot: { paramMap: convertToParamMap({ faseId: 'fase-1' }) } },
        },
      ],
    }).compileComponents();

    jornada = TestBed.inject(JornadaService);
  });

  function abrirFase(ordem: number): HTMLElement {
    spyOn(jornada, 'obterDetalheDaFase').and.returnValue(
      of(fase([etapa('NAO_INICIADA')], 'e1', ordem)),
    );
    const fixture = TestBed.createComponent(Missao);
    fixture.componentInstance.missaoHabilitada.set(true);
    fixture.detectChanges();
    return fixture.nativeElement as HTMLElement;
  }

  // A legenda vem gravada na imagem do video (JC0132): uma <track> mostraria o texto
  // duas vezes.
  it('toca o trecho da propria fase, com capa e sem faixa de legenda', () => {
    const tela = abrirFase(3);

    const video = tela.querySelector('video') as HTMLVideoElement;
    const fonte = tela.querySelector('video source') as HTMLSourceElement;
    expect(fonte.getAttribute('src')).toBe('videos/missao-fase-3.mp4');
    expect(fonte.getAttribute('type')).toBe('video/mp4');
    expect(video.getAttribute('poster')).toBe('videos/missao-fase-3.jpg');
    expect(tela.querySelector('video track')).toBeNull();
  });

  // JC0132: os controles sao os do sistema, no player da missao, e nao os do navegador.
  it('nao comeca sozinho e mostra os controles do sistema', () => {
    const tela = abrirFase(1);
    const video = tela.querySelector('video') as HTMLVideoElement;

    expect(video.hasAttribute('autoplay')).toBeFalse();
    expect(video.hasAttribute('controls')).toBeFalse();
    expect(tela.querySelector('button[aria-label="Assistir à missão"]')).not.toBeNull();
    expect(tela.querySelector('input[type="range"]')).not.toBeNull();
  });

  it('diz o capitulo da historia acima do titulo', () => {
    const tela = abrirFase(2);

    expect(tela.textContent).toContain('Missão · Capítulo 2 de 5');
  });

  // RF19, reescrito na JC0132: a instrucao fica na barra de baixo, e nao num painel
  // ao lado do video.
  it('diz que o video e opcional na barra, sem painel lateral', () => {
    const tela = abrirFase(1);

    expect(tela.querySelector('.jc-barra')?.textContent).toContain(
      'O vídeo é opcional: siga para a produção quando quiser.',
    );
    expect(tela.querySelector('aside')).toBeNull();
  });

  it('o botao para a producao fica livre sem assistir ao video', () => {
    const tela = abrirFase(1);

    expect(tela.textContent).toContain('Escrever Título do Artigo');
    expect(tela.textContent).not.toContain('Aguardando conclusão da missão');
  });

  it('sem o arquivo do video, troca o player por um aviso e deixa seguir', () => {
    spyOn(jornada, 'obterDetalheDaFase').and.returnValue(of(fase([etapa('NAO_INICIADA')], 'e1', 2)));
    const fixture = TestBed.createComponent(Missao);
    fixture.componentInstance.missaoHabilitada.set(true);
    fixture.detectChanges();
    const tela = fixture.nativeElement as HTMLElement;

    (tela.querySelector('video source') as HTMLSourceElement).dispatchEvent(new Event('error'));
    fixture.detectChanges();

    expect(tela.querySelector('video')).toBeNull();
    expect(tela.textContent).toContain('Não foi possível carregar o vídeo desta fase');
    expect(tela.textContent).toContain('Escrever Título do Artigo');
  });

  it('nao sobrou nada do jogo na tela', () => {
    const tela = abrirFase(1);

    expect(tela.querySelector('iframe')).toBeNull();
    expect(tela.textContent).not.toContain('RPG Paper Maker');
    expect(tela.textContent).not.toContain('integração em validação');
  });
});

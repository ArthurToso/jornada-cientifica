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

function fase(etapas: EtapaNaFase[], etapaAtualId: string | null): DetalheFase {
  return {
    id: 'fase-1',
    ordem: 1,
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

  it('com a missao ligada, o stepper comeca por Jogar Missao', () => {
    tela.missaoHabilitada.set(true);
    tela.fase.set(fase([etapa('NAO_INICIADA')], 'e1'));

    expect(tela.passos().length).toBe(3);
    expect(tela.passos()[0].rotulo).toBe('Jogar Missão');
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

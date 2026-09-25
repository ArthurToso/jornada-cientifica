import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideRouter } from '@angular/router';

import { FaseIntroducao } from './fase-introducao';
import { DetalheFase, EstadoEtapa, EtapaNaFase } from '../../../nucleo/modelos';

function etapa(id: string, ordem: number, estado: EstadoEtapa): EtapaNaFase {
  return {
    id,
    ordem,
    nome: `Etapa ${ordem}`,
    enunciado: 'Enunciado da etapa.',
    dicas: null,
    tipoProducao: 'TEXTO_RICO',
    tamanhoMinimo: 100,
    tamanhoMaximo: 6000,
    xpConclusao: 60,
    estado,
    desbloqueada: true,
  };
}

function fase(etapas: EtapaNaFase[], etapaAtualId: string | null): DetalheFase {
  return {
    id: 'fase-2',
    ordem: 2,
    nome: 'Especialista em Introdução e Fundamentação Teórica',
    descricao: 'Descrição.',
    tempoEstimadoMinutos: 180,
    xpConclusao: 120,
    desbloqueada: true,
    orientacaoTexto: 'Orientação.',
    anexos: [],
    etapas,
    totalEtapas: etapas.length,
    etapasAprovadas: 0,
    etapaAtualId,
  };
}

describe('FaseIntroducao', () => {
  let tela: FaseIntroducao;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [FaseIntroducao],
      providers: [provideHttpClient(), provideRouter([])],
    }).compileComponents();

    tela = TestBed.createComponent(FaseIntroducao).componentInstance;
  });

  it('marca a revisita quando todas as etapas estao aprovadas', () => {
    tela.fase.set(fase([etapa('e1', 1, 'APROVADA'), etapa('e2', 2, 'APROVADA')], null));

    expect(tela.revisitando()).toBeTrue();
    expect(tela.rotuloDaAcao()).toBe('Ver produções e feedback');
  });

  it('nao marca revisita com etapa ainda por fazer', () => {
    tela.fase.set(fase([etapa('e1', 1, 'APROVADA'), etapa('e2', 2, 'EM_ANDAMENTO')], 'e2'));

    expect(tela.revisitando()).toBeFalse();
    expect(tela.rotuloDaAcao()).toBe('Escrever Etapa 2');
  });

  // Regra 3: reenviar uma etapa aprovada de uma fase concluida a devolve para analise.
  // O backend volta a apontar para ela e a tela sai da revisita sozinha.
  it('sai da revisita quando uma etapa aprovada volta para analise', () => {
    tela.fase.set(fase([etapa('e1', 1, 'EM_ANALISE'), etapa('e2', 2, 'APROVADA')], 'e1'));

    expect(tela.revisitando()).toBeFalse();
    expect(tela.rotuloDaAcao()).toBe('Ver situação da entrega');
  });

  // JC0089: a etapa bloqueada explica de qual aprovacao depende e em que pe ela esta.
  // A tela nao decide o bloqueio: le desbloqueada, que vem do backend.
  it('explica que a etapa bloqueada depende da aprovacao da anterior', () => {
    const fixture = TestBed.createComponent(FaseIntroducao);
    const artigos = { ...etapa('e1', 1, 'EM_ANALISE'), nome: 'Artigos de Referência' };
    const introducao = { ...etapa('e2', 2, 'NAO_INICIADA'), desbloqueada: false };
    fixture.componentInstance.fase.set(fase([artigos, introducao], 'e1'));
    fixture.componentInstance.carregando.set(false);
    fixture.detectChanges();

    const dependencia = (fixture.nativeElement as HTMLElement).querySelector('.jc-etapas__dependencia');
    expect(dependencia?.textContent).toContain('Abre após a aprovação de Artigos de Referência');
    expect(dependencia?.textContent).toContain('Em análise');
  });

  it('nao mostra dependencia em etapa liberada nem na primeira da fase', () => {
    tela.fase.set(fase([etapa('e1', 1, 'APROVADA'), etapa('e2', 2, 'NAO_INICIADA')], 'e2'));

    expect(tela.etapaAnterior(etapa('e1', 1, 'APROVADA'))).toBeNull();
    expect(tela.etapaAnterior(etapa('e2', 2, 'NAO_INICIADA'))?.id).toBe('e1');
  });
});

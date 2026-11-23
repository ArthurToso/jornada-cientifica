import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { Router, provideRouter } from '@angular/router';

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

  // RF13: os beneficios do professor aparecem no cartao de recompensa, e o ja ganho
  // leva o selo "Conquistado".
  it('mostra os beneficios da fase no cartao de recompensa', () => {
    const fixture = TestBed.createComponent(FaseIntroducao);
    fixture.componentInstance.fase.set(fase([etapa('e1', 1, 'APROVADA')], null));
    fixture.componentInstance.beneficios.set([
      { beneficioId: 'b1', titulo: 'Ponto extra', descricao: 'Meio ponto.', anexo: null, conquistado: true },
      { beneficioId: 'b2', titulo: 'Orientação', descricao: 'Trinta minutos.', anexo: null, conquistado: false },
    ]);
    fixture.componentInstance.carregando.set(false);
    fixture.detectChanges();

    const itens: HTMLElement[] = Array.from(
      (fixture.nativeElement as HTMLElement).querySelectorAll('.jc-beneficios__item'),
    );
    expect(itens.length).toBe(2);
    expect(itens[0].textContent).toContain('Conquistado');
    expect(itens[1].textContent).not.toContain('Conquistado');
  });

  // JC0128: com a missao desligada, a fase comeca direto pela producao.
  it('sem missao, o botao de uma fase nao iniciada leva direto a producao', () => {
    const router = TestBed.inject(Router);
    const navegar = spyOn(router, 'navigate').and.resolveTo(true);
    tela.missaoHabilitada.set(false);
    tela.fase.set(fase([etapa('e1', 1, 'NAO_INICIADA')], 'e1'));

    expect(tela.rotuloDaAcao()).toBe('Escrever Etapa 1');
    expect(tela.passos().length).toBe(2);
    tela.irParaProximoPasso();

    expect(navegar).toHaveBeenCalledWith(['/aluno/fases', 'fase-2', 'etapas', 'e1', 'escrita']);
  });

  it('sem missao, nao oferece "Rever missão"', () => {
    const fixture = TestBed.createComponent(FaseIntroducao);
    fixture.componentInstance.missaoHabilitada.set(false);
    fixture.componentInstance.fase.set(fase([etapa('e1', 1, 'EM_ANALISE')], 'e1'));
    fixture.componentInstance.carregando.set(false);
    fixture.detectChanges();

    expect((fixture.nativeElement as HTMLElement).textContent).not.toContain('Rever missão');
  });

  it('com missao, a fase nao iniciada comeca pela missao', () => {
    const router = TestBed.inject(Router);
    const navegar = spyOn(router, 'navigate').and.resolveTo(true);
    tela.missaoHabilitada.set(true);
    tela.fase.set(fase([etapa('e1', 1, 'NAO_INICIADA')], 'e1'));

    expect(tela.rotuloDaAcao()).toBe('Assistir à missão');
    expect(tela.podeReverMissao()).toBeFalse();
    tela.irParaProximoPasso();

    expect(navegar).toHaveBeenCalledWith(['/aluno/fases', 'fase-2', 'missao']);
  });

  it('com missao, oferece "Rever missão" depois que o aluno passou por ela', () => {
    tela.missaoHabilitada.set(true);
    tela.fase.set(fase([etapa('e1', 1, 'EM_ANALISE')], 'e1'));

    expect(tela.podeReverMissao()).toBeTrue();
  });

  it('sem beneficios, o cartao de recompensa nao mostra o bloco', () => {
    const fixture = TestBed.createComponent(FaseIntroducao);
    fixture.componentInstance.fase.set(fase([etapa('e1', 1, 'EM_ANDAMENTO')], 'e1'));
    fixture.componentInstance.carregando.set(false);
    fixture.detectChanges();

    expect((fixture.nativeElement as HTMLElement).querySelector('.jc-beneficios')).toBeNull();
  });
});

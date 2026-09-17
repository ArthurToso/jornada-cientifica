import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideRouter } from '@angular/router';

import { ResultadoEtapa } from './resultado-etapa';
import { DetalheFase, EstadoEtapa, EtapaNaFase } from '../../../nucleo/modelos';

function etapa(id: string, ordem: number, nome: string, estado: EstadoEtapa): EtapaNaFase {
  return {
    id,
    ordem,
    nome,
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
    orientacaoTexto: null,
    anexos: [],
    etapas,
    totalEtapas: etapas.length,
    etapasAprovadas: 1,
    etapaAtualId,
  };
}

describe('ResultadoEtapa', () => {
  let tela: ResultadoEtapa;

  const artigos = etapa('e1', 1, 'Artigos de Referência', 'APROVADA');
  const introducao = etapa('e2', 2, 'Introdução', 'NAO_INICIADA');
  const fundamentacao = etapa('e3', 3, 'Fundamentação Teórica', 'NAO_INICIADA');

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ResultadoEtapa],
      providers: [provideHttpClient(), provideRouter([])],
    }).compileComponents();

    tela = TestBed.createComponent(ResultadoEtapa).componentInstance;
  });

  it('oferece a proxima producao depois de aprovar uma etapa intermediaria', () => {
    tela.fase.set(fase([artigos, introducao, fundamentacao], 'e2'));
    tela.etapa.set(artigos);

    expect(tela.proximaEtapa()?.id).toBe('e2');
    expect(tela.rotuloDaProximaEtapa()).toBe('Continuar para: Introdução');
  });

  it('nao oferece proxima producao quando todas as etapas foram aprovadas', () => {
    tela.fase.set(fase([artigos, introducao, fundamentacao], null));
    tela.etapa.set(fundamentacao);

    expect(tela.proximaEtapa()).toBeNull();
  });

  // Revisao pendente: o aluno tem de ficar onde esta, corrigindo.
  it('nao oferece proxima producao quando a etapa atual e esta mesma', () => {
    tela.fase.set(fase([artigos, introducao, fundamentacao], 'e1'));
    tela.etapa.set(artigos);

    expect(tela.proximaEtapa()).toBeNull();
  });

  it('avisa que o aluno esta voltando quando a etapa atual e anterior a esta', () => {
    const artigosEmRevisao = etapa('e1', 1, 'Artigos de Referência', 'REVISAO_NECESSARIA');
    tela.fase.set(fase([artigosEmRevisao, introducao, fundamentacao], 'e1'));
    tela.etapa.set(etapa('e2', 2, 'Introdução', 'APROVADA'));

    expect(tela.proximaEtapa()?.id).toBe('e1');
    expect(tela.rotuloDaProximaEtapa()).toBe('Voltar para: Artigos de Referência');
  });

  it('numa fase de uma etapa so, nao oferece continuacao', () => {
    const titulo = etapa('t1', 1, 'Título do Artigo', 'APROVADA');
    tela.fase.set(fase([titulo], null));
    tela.etapa.set(titulo);

    expect(tela.proximaEtapa()).toBeNull();
  });
});

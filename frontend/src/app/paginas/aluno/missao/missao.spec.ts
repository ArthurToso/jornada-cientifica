import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { Router, provideRouter } from '@angular/router';

import { Missao } from './missao';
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
});

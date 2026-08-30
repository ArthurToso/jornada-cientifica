import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideRouter } from '@angular/router';

import { AvaliarSubmissao } from './avaliar-submissao';
import { DetalheAvaliacao, SubmissaoNoHistorico } from '../../../nucleo/modelos';

function submissao(id: string, numeroVersao: number): SubmissaoNoHistorico {
  return {
    id,
    numeroVersao,
    conteudo: 'conteudo da versao ' + numeroVersao,
    tamanhoCaracteres: 20,
    enviadaEm: '2026-08-29T12:00:00Z',
    valorDoMomento: false,
    feedback: null,
  };
}

function detalhe(historico: SubmissaoNoHistorico[], emAvaliacao: string): DetalheAvaliacao {
  return {
    submissaoId: emAvaliacao,
    etapaId: 'etapa-1',
    etapaNome: 'Título do Artigo',
    alunoNome: 'Aluno Um',
    ehAVersaoMaisRecente: true,
    submissao: historico.filter((s) => s.id === emAvaliacao)[0],
    historico,
  };
}

describe('AvaliarSubmissao', () => {
  let tela: AvaliarSubmissao;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AvaliarSubmissao],
      providers: [provideHttpClient(), provideRouter([])],
    }).compileComponents();

    tela = TestBed.createComponent(AvaliarSubmissao).componentInstance;
  });

  // A regra que a professora pediu: o aluno precisa saber o que corrigir.
  it('nao deixa solicitar revisao sem feedback escrito', () => {
    tela.comentario.set('');
    expect(tela.podeSolicitarRevisao()).toBeFalse();

    tela.comentario.set('   ');
    expect(tela.podeSolicitarRevisao()).toBeFalse();
  });

  it('libera solicitar revisao quando ha feedback', () => {
    tela.comentario.set('Especifique melhor o escopo do trabalho.');
    expect(tela.podeSolicitarRevisao()).toBeTrue();
  });

  it('separa a versao em avaliacao das tentativas anteriores', () => {
    const historico = [submissao('c', 3), submissao('b', 2), submissao('a', 1)];
    tela.detalhe.set(detalhe(historico, 'c'));

    const anteriores = tela.tentativasAnteriores();

    expect(anteriores.length).toBe(2);
    expect(anteriores.map((s) => s.numeroVersao)).toEqual([2, 1]);
  });

  it('nao aceita parecer quando o aluno ja reenviou depois desta versao', () => {
    const historico = [submissao('a', 1)];
    const desatualizada = { ...detalhe(historico, 'a'), ehAVersaoMaisRecente: false };
    tela.detalhe.set(desatualizada);

    expect(tela.avaliavel()).toBeFalse();
  });
});

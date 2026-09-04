import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideRouter } from '@angular/router';

import { TarefaEscrita } from './tarefa-escrita';
import { Decisao, SubmissaoNoHistorico } from '../../../nucleo/modelos';

function submissao(
  id: string,
  numeroVersao: number,
  decisao: Decisao | null,
): SubmissaoNoHistorico {
  return {
    id,
    numeroVersao,
    formato: 'TEXTO_CURTO',
    conteudo: 'titulo da versao ' + numeroVersao,
    arquivos: [],
    tamanhoCaracteres: 20,
    enviadaEm: '2026-08-29T12:00:00Z',
    valorDoMomento: false,
    feedback:
      decisao === null
        ? null
        : {
            id: 'feedback-' + id,
            submissaoId: id,
            professorId: 'professora-1',
            decisao,
            comentario: 'Especifique melhor o escopo.',
            avaliadoEm: '2026-08-29T13:00:00Z',
          },
  };
}

describe('TarefaEscrita', () => {
  let tela: TarefaEscrita;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [TarefaEscrita],
      providers: [provideHttpClient(), provideRouter([])],
    }).compileComponents();

    tela = TestBed.createComponent(TarefaEscrita).componentInstance;
  });

  // O backend entrega da mais recente para a mais antiga; a conversa se le ao
  // contrario, terminando no ultimo parecer, logo acima do campo de escrita.
  it('mostra a conversa em ordem cronologica', () => {
    tela.historico.set([
      submissao('c', 3, null),
      submissao('b', 2, 'REVISAO_NECESSARIA'),
      submissao('a', 1, 'REVISAO_NECESSARIA'),
    ]);

    const versoes: number[] = tela.conversa().map((item) => item.numeroVersao);

    expect(versoes).toEqual([1, 2, 3]);
  });

  it('nao altera a lista original ao inverter a ordem', () => {
    const original: SubmissaoNoHistorico[] = [submissao('b', 2, null), submissao('a', 1, null)];
    tela.historico.set(original);

    tela.conversa();

    expect(original.map((item) => item.numeroVersao)).toEqual([2, 1]);
  });

  it('reconhece que ha pedido de revisao na versao mais recente', () => {
    tela.historico.set([submissao('b', 2, 'REVISAO_NECESSARIA'), submissao('a', 1, 'APROVADO')]);

    expect(tela.revisaoPendente()).toBeTrue();
  });

  it('nao acusa revisao pendente quando a versao mais recente ainda nao foi avaliada', () => {
    tela.historico.set([submissao('b', 2, null), submissao('a', 1, 'REVISAO_NECESSARIA')]);

    expect(tela.revisaoPendente()).toBeFalse();
  });

  it('nao acusa revisao pendente na primeira vez, sem historico', () => {
    tela.historico.set([]);

    expect(tela.revisaoPendente()).toBeFalse();
  });
});

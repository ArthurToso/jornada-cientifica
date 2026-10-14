import { signal } from '@angular/core';
import { FotoDePerfilService } from '../../../nucleo/foto-de-perfil-service';
import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideRouter } from '@angular/router';

import { AvaliarSubmissao } from './avaliar-submissao';
import { DetalheAvaliacao, SubmissaoNoHistorico } from '../../../nucleo/modelos';

function submissao(id: string, numeroVersao: number): SubmissaoNoHistorico {
  return {
    id,
    numeroVersao,
    formato: 'TEXTO_CURTO',
    conteudo: 'conteudo da versao ' + numeroVersao,
    arquivos: [],
    tamanhoCaracteres: 20,
    enviadaEm: '2026-08-29T12:00:00Z',
    valorDoMomento: false,
    feedback: null,
  };
}

function comFeedback(submissao: SubmissaoNoHistorico): SubmissaoNoHistorico {
  return {
    ...submissao,
    feedback: {
      id: 'fb-' + submissao.id,
      submissaoId: submissao.id,
      professorId: 'prof-1',
      decisao: 'APROVADO',
      comentario: 'Ficou bom.',
      avaliadoEm: '2026-08-30T12:00:00Z',
    },
  };
}

function detalhe(historico: SubmissaoNoHistorico[], emAvaliacao: string): DetalheAvaliacao {
  return {
    submissaoId: emAvaliacao,
    etapaId: 'etapa-1',
    etapaNome: 'Título do Artigo',
    alunoNome: 'Aluno Um',
    alunoId: 'aluno-1',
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
      providers: [
        provideHttpClient(),
        provideRouter([]),
        // A conversa desenha avatares; sem isto, eles buscariam a foto na rede de verdade.
        { provide: FotoDePerfilService, useValue: { foto: () => signal(null) } },
      ],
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

  // A conversa se le de cima para baixo: a tentativa mais antiga primeiro.
  it('monta a conversa das tentativas anteriores em ordem cronologica', () => {
    const historico = [submissao('c', 3), submissao('b', 2), submissao('a', 1)];
    tela.detalhe.set(detalhe(historico, 'c'));

    const conversa = tela.conversaAnterior();

    expect(conversa.map((s) => s.numeroVersao)).toEqual([1, 2]);
  });

  // Vindo da aba "ja avaliadas", a tela e consulta: Feedback e imutavel, um segundo
  // parecer na mesma submissao seria recusado pelo backend com 409.
  it('nao aceita parecer quando a submissao ja tem feedback', () => {
    const avaliada = comFeedback(submissao('a', 1));
    tela.detalhe.set(detalhe([avaliada], 'a'));

    expect(tela.jaAvaliada()).toBeTrue();
    expect(tela.avaliavel()).toBeFalse();
    expect(tela.parecerRegistrado()?.decisao).toBe('APROVADO');
  });

  it('aceita parecer na versao mais recente ainda sem feedback', () => {
    tela.detalhe.set(detalhe([submissao('a', 1)], 'a'));

    expect(tela.jaAvaliada()).toBeFalse();
    expect(tela.avaliavel()).toBeTrue();
  });

  it('nao aceita parecer quando o aluno ja reenviou depois desta versao', () => {
    const historico = [submissao('a', 1)];
    const desatualizada = { ...detalhe(historico, 'a'), ehAVersaoMaisRecente: false };
    tela.detalhe.set(desatualizada);

    expect(tela.avaliavel()).toBeFalse();
  });
});

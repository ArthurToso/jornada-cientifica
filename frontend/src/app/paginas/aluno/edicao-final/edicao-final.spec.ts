import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter } from '@angular/router';

import { EdicaoFinal, SecaoEmEdicao, criarSecaoEmEdicao, montarConteudoDoArtigoFinal } from './edicao-final';
import { SecaoEdicaoFinal } from '../../../nucleo/modelos';

function dados(parcial: Partial<SecaoEdicaoFinal>): SecaoEdicaoFinal {
  return {
    chave: 'metodologia',
    titulo: 'Metodologia',
    etapaOrigemId: 'origem-metodologia',
    formato: 'TEXTO_CURTO',
    conteudo: 'texto ajustado no artigo final',
    formatoDeOrigem: 'TEXTO_CURTO',
    conteudoDeOrigem: 'texto da etapa de origem',
    tamanhoMinimo: 10,
    tamanhoMaximo: 100,
    ...parcial,
  };
}

function secao(parcial: Partial<SecaoEdicaoFinal>): SecaoEmEdicao {
  const valores = dados(parcial);
  return criarSecaoEmEdicao(valores, valores.formato, valores.conteudo, 0);
}

describe('EdicaoFinal', () => {
  let tela: EdicaoFinal;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [EdicaoFinal],
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    }).compileComponents();

    tela = TestBed.createComponent(EdicaoFinal).componentInstance;
  });

  it('libera o envio quando todas as secoes estao dentro do limite da origem', () => {
    tela.secoes.set([secao({ chave: 'titulo', titulo: 'Título' }), secao({})]);

    expect(tela.podeEnviar()).toBeTrue();
    expect(tela.secoesForaDoLimite()).toEqual([]);
  });

  it('bloqueia o envio e diz qual secao esta fora do limite', () => {
    tela.secoes.set([secao({}), secao({ chave: 'resumo', titulo: 'Resumo', conteudo: 'curto' })]);

    expect(tela.podeEnviar()).toBeFalse();
    expect(tela.secoesForaDoLimite()).toEqual(['Resumo']);
  });

  // O limite de texto rico vale sobre o texto que o editor conta, nunca sobre o JSON.
  it('em texto rico conta os caracteres emitidos pelo editor', () => {
    const rica = secao({ formato: 'TEXTO_RICO', conteudo: '{"ops":[{"insert":"x\\n"}]}' });
    tela.secoes.set([rica]);
    expect(tela.podeEnviar()).toBeFalse();

    rica.caracteresDoEditor.set(50);

    expect(tela.podeEnviar()).toBeTrue();
  });

  it('reimportar troca so a secao confirmada pelo texto da origem e recria o editor dela', () => {
    const metodologia = secao({});
    const resultados = secao({ chave: 'resultados', titulo: 'Resultados' });
    tela.secoes.set([metodologia, resultados]);

    tela.pedirReimportacao(metodologia);
    tela.confirmarReimportacao();

    const [novaMetodologia, mesmosResultados] = tela.secoes();
    expect(novaMetodologia.valor()).toBe('texto da etapa de origem');
    expect(novaMetodologia.conteudoInicial).toBe('texto da etapa de origem');
    expect(novaMetodologia.geracao).toBe(1);
    expect(mesmosResultados).toBe(resultados);
    expect(tela.secaoParaReimportar()).toBeNull();
  });

  it('cancelar a reimportacao nao muda nada', () => {
    const metodologia = secao({});
    tela.secoes.set([metodologia]);

    tela.pedirReimportacao(metodologia);
    tela.cancelarReimportacao();

    expect(tela.secoes()[0]).toBe(metodologia);
    expect(tela.secaoParaReimportar()).toBeNull();
  });
});

describe('montarConteudoDoArtigoFinal', () => {
  it('grava as secoes na ordem, com a etapa de origem, e apara so o texto curto', () => {
    const curta = secao({ conteudo: '  com espacos  ' });
    const delta = '{"ops":[{"insert":" texto \\n"}]}';
    const rica = secao({ chave: 'resumo', titulo: 'Resumo', etapaOrigemId: 'origem-resumo', formato: 'TEXTO_RICO', conteudo: delta });

    const lido = JSON.parse(montarConteudoDoArtigoFinal([curta, rica]));

    expect(lido.secoes.length).toBe(2);
    expect(lido.secoes[0]).toEqual({
      chave: 'metodologia',
      titulo: 'Metodologia',
      etapaOrigemId: 'origem-metodologia',
      formato: 'TEXTO_CURTO',
      conteudo: 'com espacos',
    });
    expect(lido.secoes[1].conteudo).toBe(delta);
  });
});

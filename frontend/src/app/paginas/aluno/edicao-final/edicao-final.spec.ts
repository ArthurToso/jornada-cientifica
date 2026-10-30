import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ActivatedRoute, convertToParamMap, provideRouter } from '@angular/router';

import { EdicaoFinal, SecaoEmEdicao, criarSecaoEmEdicao, montarConteudoDoArtigoFinal } from './edicao-final';
import { DetalheFase, EdicaoFinal as EdicaoFinalDTO, EtapaNaFase, SecaoEdicaoFinal } from '../../../nucleo/modelos';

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

// JC0125: com as secoes vindas do servidor dentro do limite, o envio libera sem o aluno
// digitar. Desenha os editores de verdade, porque o defeito estava no ngx-quill nao
// avisar o texto carregado — com o contador simulado, o teste passaria mesmo com o erro.
describe('EdicaoFinal com o artigo carregado', () => {
  const etapa: EtapaNaFase = {
    id: 'etapa-final',
    ordem: 3,
    nome: 'Edição final',
    enunciado: 'Revise o artigo inteiro.',
    dicas: null,
    tipoProducao: 'ARTIGO_FINAL',
    tamanhoMinimo: null,
    tamanhoMaximo: null,
    xpConclusao: 100,
    estado: 'NAO_INICIADA',
    desbloqueada: true,
  };

  const fase: DetalheFase = {
    id: 'fase-5',
    ordem: 5,
    nome: 'Boss Fight: O Criador de Artigos',
    descricao: '',
    tempoEstimadoMinutos: 60,
    xpConclusao: 200,
    desbloqueada: true,
    orientacaoTexto: null,
    anexos: [],
    etapas: [etapa],
    totalEtapas: 1,
    etapasAprovadas: 0,
    etapaAtualId: etapa.id,
  };

  const rascunho: EdicaoFinalDTO = {
    etapaId: etapa.id,
    ultimaVersao: null,
    secoes: [
      dados({ chave: 'titulo', titulo: 'Título', conteudo: 'Um título com tamanho certo' }),
      dados({
        chave: 'introducao',
        titulo: 'Introdução',
        formato: 'TEXTO_RICO',
        conteudo: '{"ops":[{"insert":"Introdução já escrita na Fase 2\\n"}]}',
        formatoDeOrigem: 'TEXTO_RICO',
      }),
    ],
  };

  it('libera o envio logo depois de carregar, sem o aluno digitar', async () => {
    await TestBed.configureTestingModule({
      imports: [EdicaoFinal],
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        provideRouter([]),
        {
          provide: ActivatedRoute,
          useValue: { snapshot: { paramMap: convertToParamMap({ faseId: fase.id, etapaId: etapa.id }) } },
        },
      ],
    }).compileComponents();
    const fixture = TestBed.createComponent(EdicaoFinal);
    const http = TestBed.inject(HttpTestingController);

    fixture.detectChanges();
    http.expectOne((pedido) => pedido.url.endsWith(`/jornada/fases/${fase.id}`)).flush(fase);
    http.expectOne((pedido) => pedido.url.endsWith('/artigo/edicao-final')).flush(rascunho);
    http.expectOne((pedido) => pedido.url.endsWith(`/etapas/${etapa.id}/submissoes`)).flush([]);
    fixture.detectChanges();

    // O ngx-quill cria o editor de forma assincrona; espera quadro a quadro.
    const tela = fixture.componentInstance;
    for (let quadro = 0; quadro < 100 && !tela.podeEnviar(); quadro++) {
      await new Promise((pronto) => requestAnimationFrame(pronto));
    }

    expect(tela.secoes()[1].caracteresDoEditor()).toBe('Introdução já escrita na Fase 2'.length);
    expect(tela.podeEnviar()).toBeTrue();
  });
});

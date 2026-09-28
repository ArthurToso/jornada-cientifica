import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ActivatedRoute, Router, convertToParamMap, provideRouter } from '@angular/router';

import { ArquivoNaTela, TarefaArquivos } from './tarefa-arquivos';
import { Arquivo, DetalheFase, EtapaNaFase, SubmissaoNoHistorico } from '../../../nucleo/modelos';

const API = 'http://localhost:8080/api';

function etapa(): EtapaNaFase {
  return {
    id: 'etapa-1',
    ordem: 1,
    nome: 'Artigos de Referência',
    enunciado: 'Envie de 3 a 5 artigos científicos em PDF.',
    dicas: 'Prefira artigos dos últimos cinco anos.',
    tipoProducao: 'ARQUIVOS',
    tamanhoMinimo: 3,
    tamanhoMaximo: 5,
    xpConclusao: 40,
    estado: 'REVISAO_NECESSARIA',
    desbloqueada: true,
  };
}

function fase(): DetalheFase {
  return {
    id: 'fase-2',
    ordem: 2,
    nome: 'Especialista em Introdução e Fundamentação Teórica',
    descricao: '',
    tempoEstimadoMinutos: 60,
    xpConclusao: 50,
    desbloqueada: true,
    orientacaoTexto: null,
    anexos: [],
    etapas: [etapa()],
    totalEtapas: 3,
    etapasAprovadas: 0,
    etapaAtualId: 'etapa-1',
  };
}

function pdf(id: string): Arquivo {
  return {
    id,
    nomeOriginal: id + '.pdf',
    tipoConteudo: 'application/pdf',
    tamanhoBytes: 1024,
    enviadoPor: 'aluno-1',
  };
}

function versao(numeroVersao: number, ids: string[]): SubmissaoNoHistorico {
  const arquivos: Arquivo[] = [];
  for (const id of ids) {
    arquivos.push(pdf(id));
  }
  return {
    id: 'sub-' + numeroVersao,
    numeroVersao,
    formato: 'ARQUIVOS',
    conteudo: null,
    tamanhoCaracteres: 0,
    arquivos,
    enviadaEm: '2026-09-20T12:00:00Z',
    valorDoMomento: true,
    feedback: null,
  };
}

/** Um PDF que acabou de subir nesta visita, ja com id. */
function subidoAgora(id: string): ArquivoNaTela {
  return { nome: id + '.pdf', tamanhoBytes: 2048, percentual: 100, id, erro: null, daVersao: null };
}

describe('TarefaArquivos', () => {
  let http: HttpTestingController;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [TarefaArquivos],
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        provideRouter([]),
        {
          provide: ActivatedRoute,
          useValue: { snapshot: { paramMap: convertToParamMap({ faseId: 'fase-2', etapaId: 'etapa-1' }) } },
        },
      ],
    }).compileComponents();
    http = TestBed.inject(HttpTestingController);
  });

  /** Abre a tela respondendo as duas chamadas do carregamento com o historico dado. */
  function abrir(historico: SubmissaoNoHistorico[]): ComponentFixture<TarefaArquivos> {
    const fixture = TestBed.createComponent(TarefaArquivos);
    fixture.detectChanges();
    http.expectOne(`${API}/jornada/fases/fase-2`).flush(fase());
    http.expectOne(`${API}/jornada/etapas/etapa-1/submissoes`).flush(historico);
    fixture.detectChanges();
    return fixture;
  }

  it('na primeira entrega a lista comeca vazia', () => {
    const tela = abrir([]).componentInstance;

    expect(tela.arquivos()).toEqual([]);
    expect(tela.versaoAtual()).toBeNull();
    expect(tela.podeEntregar()).toBeFalse();
  });

  it('com entrega anterior, a lista parte dos PDFs da versao mais recente', () => {
    // O backend manda o historico da versao mais recente para a mais antiga.
    const tela = abrir([versao(2, ['a', 'b', 'c']), versao(1, ['x', 'y', 'z'])]).componentInstance;

    expect(tela.arquivos().map((arquivo) => arquivo.id)).toEqual(['a', 'b', 'c']);
    expect(tela.arquivos().every((arquivo) => arquivo.daVersao === 2)).toBeTrue();
    expect(tela.podeEntregar()).toBeTrue();
  });

  /** O cenario da issue: v1 com 3, tira 1, acrescenta 2 -> a v2 sai com 4. */
  it('tirar um e acrescentar dois entrega uma versao com os quatro que ficaram', () => {
    const fixture = abrir([versao(1, ['a', 'b', 'c'])]);
    const tela = fixture.componentInstance;
    spyOn(TestBed.inject(Router), 'navigate');

    tela.removerDaLista('b.pdf');
    tela.arquivos.set([...tela.arquivos(), subidoAgora('d'), subidoAgora('e')]);
    tela.entregar();

    const entrega = http.expectOne(`${API}/jornada/etapas/etapa-1/submissoes/arquivos`);
    expect(entrega.request.body).toEqual({ arquivoIds: ['a', 'c', 'd', 'e'] });
  });

  it('so libera a entrega entre o minimo e o maximo da etapa', () => {
    const tela = abrir([versao(1, ['a', 'b', 'c'])]).componentInstance;

    tela.removerDaLista('c.pdf');
    expect(tela.faltam()).toBe(1);
    expect(tela.podeEntregar()).toBeFalse();

    tela.arquivos.set([...tela.arquivos(), subidoAgora('d'), subidoAgora('e'), subidoAgora('f')]);
    expect(tela.prontos().length).toBe(5);
    expect(tela.podeEntregar()).toBeTrue();

    tela.arquivos.set([...tela.arquivos(), subidoAgora('g')]);
    expect(tela.sobram()).toBe(1);
    expect(tela.podeEntregar()).toBeFalse();
  });

  /** Uma entrega feita quando o maximo ainda era 10 abre acima do limite novo. */
  it('entrega antiga com mais que o maximo pede para tirar da lista', () => {
    const fixture = abrir([versao(1, ['a', 'b', 'c', 'd', 'e', 'f', 'g'])]);

    expect(fixture.componentInstance.sobram()).toBe(2);
    expect(fixture.componentInstance.podeEntregar()).toBeFalse();
    expect(fixture.nativeElement.querySelector('.jc-contador').textContent).toContain('Tire 2 da lista.');
  });

  it('com a lista cheia, nao sobe mais nada e avisa o limite', () => {
    const fixture = abrir([versao(1, ['a', 'b', 'c', 'd', 'e'])]);
    const tela = fixture.componentInstance;
    const campo = { files: [new File(['%PDF'], 'novo.pdf', { type: 'application/pdf' })], value: '' };

    expect(tela.listaCheia()).toBeTrue();
    tela.aoEscolherArquivos({ target: campo } as unknown as Event);

    http.expectNone(`${API}/jornada/etapas/etapa-1/arquivos`);
    expect(tela.erro()).toContain('no máximo 5');
    expect(tela.arquivos().length).toBe(5);
    fixture.detectChanges();
    const input: HTMLInputElement = fixture.nativeElement.querySelector('input[type="file"]');
    expect(input.disabled).toBeTrue();
  });

  it('mostra o intervalo da etapa no contador', () => {
    const fixture = abrir([versao(1, ['a', 'b', 'c', 'd'])]);

    expect(fixture.nativeElement.querySelector('.jc-contador').textContent).toContain('4 de 3 a 5 artigos.');
  });

  it('mostra as dicas cadastradas na etapa', () => {
    const fixture = abrir([]);
    const gatilho: HTMLButtonElement = fixture.nativeElement.querySelector('.jc-dicas__gatilho');

    gatilho.click();
    fixture.detectChanges();

    expect(fixture.nativeElement.querySelector('.jc-dicas__texto').textContent).toContain(
      'Prefira artigos dos últimos cinco anos.',
    );
  });
});

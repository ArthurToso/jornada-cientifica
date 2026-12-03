import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';

import { API_BASE } from '../../../nucleo/api';
import { EmblemaDoCatalogo, FaseParaProfessor, TrechoDaFrase } from '../../../nucleo/modelos';
import { PublicarOrientacao } from './publicar-orientacao';

function faseDoProfessor(ordem: number): FaseParaProfessor {
  return {
    id: `fase-${ordem}`,
    ordem,
    nome: `Fase ${ordem}`,
    descricao: 'Descrição.',
    tempoEstimadoMinutos: 60,
    xpConclusao: 50,
    totalEtapas: 2,
    orientacaoTexto: null,
    anexos: [],
    orientacaoAtualizadaEm: null,
    etapas: [
      { id: `etapa-${ordem}-1`, ordem: 1, nome: `Etapa ${ordem}.1`, dicas: `Dica ${ordem}.1` },
      { id: `etapa-${ordem}-2`, ordem: 2, nome: `Etapa ${ordem}.2`, dicas: null },
    ],
  };
}

function trecho(ordem: number, texto: string | null): TrechoDaFrase {
  return { faseId: `fase-${ordem}`, faseOrdem: ordem, faseNome: `Fase ${ordem}`, texto };
}

function medalha(ordem: number): EmblemaDoCatalogo {
  return { faseOrdem: ordem, nome: `Medalha ${ordem}` };
}

let http: HttpTestingController;

async function abrir(trechos: TrechoDaFrase[] = [trecho(1, null), trecho(2, null), trecho(3, null)]) {
  await TestBed.configureTestingModule({
    imports: [PublicarOrientacao],
    providers: [provideHttpClient(), provideHttpClientTesting()],
  }).compileComponents();
  http = TestBed.inject(HttpTestingController);

  const fixture = TestBed.createComponent(PublicarOrientacao);
  fixture.detectChanges();
  http.expectOne(`${API_BASE}/professor/fases`).flush([faseDoProfessor(1), faseDoProfessor(2), faseDoProfessor(3)]);
  http.expectOne(`${API_BASE}/professor/frase`).flush(trechos);
  http.expectOne(`${API_BASE}/professor/emblemas`).flush([medalha(1), medalha(2), medalha(3)]);
  fixture.detectChanges();
  return fixture;
}

// RF89: o cartao "Frase da jornada" na tela de Orientacoes.
describe('PublicarOrientacao, frase da jornada', () => {
  afterEach(() => http.verify());

  it('abre com o trecho da fase selecionada no campo e a previa da frase', async () => {
    const fixture = await abrir([trecho(1, 'Grandes'), trecho(2, 'ideias'), trecho(3, null)]);
    const tela = fixture.nativeElement as HTMLElement;

    expect(fixture.componentInstance.trecho()).toBe('Grandes');
    const caixas = [...tela.querySelectorAll('.jc-previa-frase__caixa')].map((no) => no.textContent?.trim());
    expect(caixas).toEqual(['Grandes', 'ideias', 'sem palavra']);
    expect(tela.querySelector('.jc-previa-frase__item--editando')?.textContent).toContain('Fase 1');
    expect(tela.querySelectorAll('.jc-previa-frase__item--falta').length).toBe(1);
  });

  it('trocar de fase troca o campo', async () => {
    const fixture = await abrir([trecho(1, 'Grandes'), trecho(2, 'ideias'), trecho(3, null)]);

    fixture.componentInstance.selecionarFase('fase-2');
    expect(fixture.componentInstance.trecho()).toBe('ideias');

    fixture.componentInstance.selecionarFase('fase-3');
    expect(fixture.componentInstance.trecho()).toBe('');
    expect(fixture.componentInstance.faseTemTrecho()).toBeFalse();
  });

  it('salvar manda o texto sem os espacos das pontas e atualiza a previa', async () => {
    const fixture = await abrir();
    const tela = fixture.componentInstance;

    tela.trecho.set('  Grandes  ');
    tela.salvarTrecho();
    const pedido = http.expectOne(`${API_BASE}/professor/frase/fases/fase-1`);
    expect(pedido.request.method).toBe('PUT');
    expect(pedido.request.body).toEqual({ texto: 'Grandes' });
    pedido.flush(trecho(1, 'Grandes'));

    expect(tela.trechos()[0].texto).toBe('Grandes');
    expect(tela.faseTemTrecho()).toBeTrue();
    expect(tela.sucesso()).toContain('Palavra da Fase 1 salva');
  });

  it('nao deixa salvar em branco nem com mais de 40 caracteres', async () => {
    const fixture = await abrir();
    const tela = fixture.componentInstance;

    tela.trecho.set('   ');
    expect(tela.podeSalvarTrecho()).toBeFalse();
    tela.trecho.set('a'.repeat(41));
    expect(tela.podeSalvarTrecho()).toBeFalse();
    tela.trecho.set('a'.repeat(40));
    expect(tela.podeSalvarTrecho()).toBeTrue();
  });

  it('limpar deixa a fase sem palavra', async () => {
    const fixture = await abrir([trecho(1, 'Grandes'), trecho(2, null), trecho(3, null)]);
    const tela = fixture.componentInstance;

    tela.limparTrecho();
    const pedido = http.expectOne(`${API_BASE}/professor/frase/fases/fase-1`);
    expect(pedido.request.method).toBe('DELETE');
    pedido.flush(null);

    expect(tela.trechos()[0].texto).toBeNull();
    expect(tela.trecho()).toBe('');
    expect(tela.sucesso()).toContain('ficou sem palavra');
  });
});

// RF90: o cartao "Nomes desta fase" (opcao G do canvas).
describe('PublicarOrientacao, nomes desta fase', () => {
  afterEach(() => http.verify());

  it('abre com os nomes atuais da fase, da medalha e das etapas', async () => {
    const fixture = await abrir();
    const tela = fixture.nativeElement as HTMLElement;
    const componente = fixture.componentInstance;

    expect(componente.nomeDaFase()).toBe('Fase 1');
    expect(componente.nomeDaMedalha()).toBe('Medalha 1');
    expect(componente.nomesDasEtapas().map((etapa) => etapa.nome)).toEqual(['Etapa 1.1', 'Etapa 1.2']);
    expect((tela.querySelector('#nome-da-etapa-2') as HTMLInputElement).value).toBe('Etapa 1.2');
    expect(tela.querySelector('.jc-nomes__imagem')?.getAttribute('src')).toBe('medalha-fase1.svg');
  });

  it('sem mudanca nao deixa salvar; nome em branco tambem nao', async () => {
    const fixture = await abrir();
    const componente = fixture.componentInstance;

    expect(componente.podeSalvarNomes()).toBeFalse();

    componente.nomeDaFase.set('   ');
    expect(componente.podeSalvarNomes()).toBeFalse();

    componente.nomeDaFase.set('a'.repeat(151));
    expect(componente.podeSalvarNomes()).toBeFalse();

    componente.nomeDaFase.set('Primeiros passos');
    expect(componente.podeSalvarNomes()).toBeTrue();
  });

  it('trocar de fase poe nos campos os nomes da outra fase', async () => {
    const fixture = await abrir();
    const componente = fixture.componentInstance;

    componente.nomeDaFase.set('Rascunho que nao foi salvo');
    componente.selecionarFase('fase-2');

    expect(componente.nomeDaFase()).toBe('Fase 2');
    expect(componente.nomeDaMedalha()).toBe('Medalha 2');
    expect(componente.nomesDasEtapas()[0].nome).toBe('Etapa 2.1');
  });

  it('salva fase e so a etapa que mudou, depois a medalha', async () => {
    const fixture = await abrir();
    const componente = fixture.componentInstance;

    componente.nomeDaFase.set(' Primeiros passos ');
    componente.trocarNomeDaEtapa('etapa-1-2', 'Título');
    componente.nomeDaMedalha.set('Primeiro título');
    componente.salvarNomes();

    const pedidoDaFase = http.expectOne(`${API_BASE}/professor/fases/fase-1/nomes`);
    expect(pedidoDaFase.request.method).toBe('PUT');
    expect(pedidoDaFase.request.body).toEqual({
      nome: 'Primeiros passos',
      etapas: [{ etapaId: 'etapa-1-2', nome: 'Título' }],
    });
    const faseSalva = faseDoProfessor(1);
    faseSalva.nome = 'Primeiros passos';
    faseSalva.etapas[1].nome = 'Título';
    pedidoDaFase.flush(faseSalva);

    const pedidoDaMedalha = http.expectOne(`${API_BASE}/professor/emblemas/fase/1`);
    expect(pedidoDaMedalha.request.method).toBe('PUT');
    expect(pedidoDaMedalha.request.body).toEqual({ nome: 'Primeiro título' });
    pedidoDaMedalha.flush({ faseOrdem: 1, nome: 'Primeiro título' });

    expect(componente.faseSelecionada()?.nome).toBe('Primeiros passos');
    expect(componente.medalhaSalva()).toBe('Primeiro título');
    expect(componente.podeSalvarNomes()).toBeFalse();
    expect(componente.sucesso()).toContain('Nomes da Fase 1 salvos');
  });

  it('so a medalha mudou: nao chama a rota da fase', async () => {
    const fixture = await abrir();
    const componente = fixture.componentInstance;

    componente.nomeDaMedalha.set('Primeiro título');
    componente.salvarNomes();

    http.expectNone(`${API_BASE}/professor/fases/fase-1/nomes`);
    http.expectOne(`${API_BASE}/professor/emblemas/fase/1`).flush({ faseOrdem: 1, nome: 'Primeiro título' });
    expect(componente.sucesso()).toContain('Nomes da Fase 1 salvos');
  });

  it('se a medalha falhar depois da fase, a mensagem diz o que ficou salvo', async () => {
    const fixture = await abrir();
    const componente = fixture.componentInstance;

    componente.nomeDaFase.set('Primeiros passos');
    componente.nomeDaMedalha.set('Primeiro título');
    componente.salvarNomes();

    const faseSalva = faseDoProfessor(1);
    faseSalva.nome = 'Primeiros passos';
    http.expectOne(`${API_BASE}/professor/fases/fase-1/nomes`).flush(faseSalva);
    http.expectOne(`${API_BASE}/professor/emblemas/fase/1`).flush(null, { status: 500, statusText: 'Erro' });

    expect(componente.erro()).toContain('foram salvos, mas o da medalha não');
    expect(componente.faseSelecionada()?.nome).toBe('Primeiros passos');
  });
});

// JC0134: o cartao "Dicas das etapas" na tela de Orientacoes.
describe('PublicarOrientacao, dicas das etapas', () => {
  afterEach(() => http.verify());

  it('abre com as dicas salvas; etapa sem dicas vira campo vazio com o pedido de cadastro', async () => {
    const fixture = await abrir();
    const tela = fixture.nativeElement as HTMLElement;
    const componente = fixture.componentInstance;

    expect(componente.dicasDasEtapas().map((etapa) => etapa.dicas)).toEqual(['Dica 1.1', '']);
    const campoVazio = tela.querySelector('#dicas-da-etapa-2') as HTMLTextAreaElement;
    expect(campoVazio.value).toBe('');
    expect(campoVazio.placeholder).toContain('Cadastre aqui as dicas desta produção');
    expect(tela.querySelector('label[for="dicas-da-etapa-2"]')?.textContent).toContain('Etapa 2 · Etapa 1.2');
  });

  it('sem mudanca nao deixa salvar; acima de 2000 caracteres tambem nao', async () => {
    const fixture = await abrir();
    const componente = fixture.componentInstance;

    expect(componente.podeSalvarDicas()).toBeFalse();

    componente.trocarDicasDaEtapa('etapa-1-2', '   ');
    expect(componente.podeSalvarDicas()).toBeFalse();

    componente.trocarDicasDaEtapa('etapa-1-2', 'a'.repeat(2001));
    expect(componente.podeSalvarDicas()).toBeFalse();

    componente.trocarDicasDaEtapa('etapa-1-2', 'Descreva o método.');
    expect(componente.podeSalvarDicas()).toBeTrue();
  });

  it('salva so as etapas que mudaram, sem os espacos das pontas; apagar manda texto vazio', async () => {
    const fixture = await abrir();
    const componente = fixture.componentInstance;

    componente.trocarDicasDaEtapa('etapa-1-1', '');
    componente.trocarDicasDaEtapa('etapa-1-2', '  Descreva o método.  ');
    componente.salvarDicas();

    const pedido = http.expectOne(`${API_BASE}/professor/fases/fase-1/dicas`);
    expect(pedido.request.method).toBe('PUT');
    expect(pedido.request.body).toEqual({
      etapas: [
        { etapaId: 'etapa-1-1', dicas: '' },
        { etapaId: 'etapa-1-2', dicas: 'Descreva o método.' },
      ],
    });
    const faseSalva = faseDoProfessor(1);
    faseSalva.etapas[0].dicas = null;
    faseSalva.etapas[1].dicas = 'Descreva o método.';
    pedido.flush(faseSalva);

    expect(componente.dicasDasEtapas().map((etapa) => etapa.dicas)).toEqual(['', 'Descreva o método.']);
    expect(componente.podeSalvarDicas()).toBeFalse();
    expect(componente.sucesso()).toContain('Dicas da Fase 1 salvas');
  });

  it('trocar de fase poe nos campos as dicas da outra fase', async () => {
    const fixture = await abrir();
    const componente = fixture.componentInstance;

    componente.trocarDicasDaEtapa('etapa-1-1', 'Rascunho que nao foi salvo');
    componente.selecionarFase('fase-2');

    expect(componente.dicasDasEtapas()[0].dicas).toBe('Dica 2.1');
  });

  it('erro do servidor aparece e os campos continuam com o que foi digitado', async () => {
    const fixture = await abrir();
    const componente = fixture.componentInstance;

    componente.trocarDicasDaEtapa('etapa-1-2', 'Descreva o método.');
    componente.salvarDicas();
    http.expectOne(`${API_BASE}/professor/fases/fase-1/dicas`).flush(null, { status: 500, statusText: 'Erro' });

    expect(componente.erro()).toBe('Não foi possível salvar as dicas.');
    expect(componente.dicasDasEtapas()[1].dicas).toBe('Descreva o método.');
  });
});

import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';

import { API_BASE } from '../../../nucleo/api';
import { FaseParaProfessor, TrechoDaFrase } from '../../../nucleo/modelos';
import { PublicarOrientacao } from './publicar-orientacao';

function faseDoProfessor(ordem: number): FaseParaProfessor {
  return {
    id: `fase-${ordem}`,
    ordem,
    nome: `Fase ${ordem}`,
    descricao: 'Descrição.',
    tempoEstimadoMinutos: 60,
    xpConclusao: 50,
    totalEtapas: 1,
    orientacaoTexto: null,
    anexos: [],
    orientacaoAtualizadaEm: null,
  };
}

function trecho(ordem: number, texto: string | null): TrechoDaFrase {
  return { faseId: `fase-${ordem}`, faseOrdem: ordem, faseNome: `Fase ${ordem}`, texto };
}

// RF89: o cartao "Frase da jornada" na tela de Orientacoes.
describe('PublicarOrientacao, frase da jornada', () => {
  let http: HttpTestingController;

  async function abrir(trechos: TrechoDaFrase[]) {
    await TestBed.configureTestingModule({
      imports: [PublicarOrientacao],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();
    http = TestBed.inject(HttpTestingController);

    const fixture = TestBed.createComponent(PublicarOrientacao);
    fixture.detectChanges();
    http.expectOne(`${API_BASE}/professor/fases`).flush([faseDoProfessor(1), faseDoProfessor(2), faseDoProfessor(3)]);
    http.expectOne(`${API_BASE}/professor/frase`).flush(trechos);
    fixture.detectChanges();
    return fixture;
  }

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
    const fixture = await abrir([trecho(1, null), trecho(2, null), trecho(3, null)]);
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
    const fixture = await abrir([trecho(1, null), trecho(2, null), trecho(3, null)]);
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

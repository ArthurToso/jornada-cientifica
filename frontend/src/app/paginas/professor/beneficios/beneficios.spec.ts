import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter } from '@angular/router';

import { Beneficios } from './beneficios';
import { Beneficio, ConcessaoDoBeneficio, FaseParaProfessor } from '../../../nucleo/modelos';

const API = 'http://localhost:8080/api';

function fase(id: string, ordem: number): FaseParaProfessor {
  return {
    id,
    ordem,
    nome: 'Fase ' + ordem,
    descricao: '',
    tempoEstimadoMinutos: 30,
    xpConclusao: 50,
    totalEtapas: 1,
    orientacaoTexto: null,
    anexos: [],
    orientacaoAtualizadaEm: null,
    etapas: [],
  };
}

function beneficio(id: string, faseId: string, ativo = true): Beneficio {
  return {
    id,
    faseId,
    titulo: 'Benefício ' + id,
    descricao: 'Descrição ' + id,
    anexo: null,
    ativo,
    criadoEm: '2026-09-28T12:00:00Z',
    quantidadeDeConcessoes: 0,
    resgatePorWhatsapp: false,
  };
}

describe('Beneficios', () => {
  let http: HttpTestingController;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Beneficios],
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    }).compileComponents();
    http = TestBed.inject(HttpTestingController);
  });

  function abrir(beneficios: Beneficio[]): ComponentFixture<Beneficios> {
    const fixture = TestBed.createComponent(Beneficios);
    fixture.detectChanges();
    http.expectOne(`${API}/professor/fases`).flush([fase('f1', 1), fase('f2', 2)]);
    http.expectOne(`${API}/professor/beneficios`).flush(beneficios);
    fixture.detectChanges();
    return fixture;
  }

  it('abre na primeira fase e mostra so os beneficios dela', () => {
    const tela = abrir([beneficio('a', 'f1'), beneficio('b', 'f2'), beneficio('c', 'f1')]).componentInstance;

    expect(tela.faseSelecionadaId()).toBe('f1');
    expect(tela.beneficiosDaFase().map((item) => item.id)).toEqual(['a', 'c']);
    expect(tela.quantidadeNaFase('f2')).toBe(1);
  });

  it('so libera o cadastro com titulo e descricao', () => {
    const tela = abrir([]).componentInstance;

    expect(tela.podeCriar()).toBeFalse();
    tela.novoTitulo.set('Ponto extra');
    expect(tela.podeCriar()).toBeFalse();
    tela.novaDescricao.set('Meio ponto.');
    expect(tela.podeCriar()).toBeTrue();
  });

  it('cadastra na fase aberta e poe o novo na lista', () => {
    const tela = abrir([]).componentInstance;
    tela.selecionarFase('f2');
    tela.novoTitulo.set('  Ponto extra ');
    tela.novaDescricao.set('Meio ponto.');

    tela.criar();

    const pedido = http.expectOne(`${API}/professor/beneficios`);
    expect(pedido.request.body).toEqual({ faseId: 'f2', titulo: 'Ponto extra', descricao: 'Meio ponto.' });
    pedido.flush(beneficio('novo', 'f2'));

    expect(tela.beneficiosDaFase().map((item) => item.id)).toEqual(['novo']);
    expect(tela.novoTitulo()).toBe('');
  });

  it('desativar troca so aquele beneficio na lista', () => {
    const tela = abrir([beneficio('a', 'f1'), beneficio('b', 'f1')]).componentInstance;

    tela.desativar(tela.beneficiosDaFase()[0]);
    http.expectOne(`${API}/professor/beneficios/a/desativacao`).flush(beneficio('a', 'f1', false));

    expect(tela.beneficiosDaFase()[0].ativo).toBeFalse();
    expect(tela.beneficiosDaFase()[1].ativo).toBeTrue();
  });

  /** Mudar a fase na edicao tira o beneficio da lista da fase aberta. */
  it('editar para outra fase tira o beneficio da fase aberta', () => {
    const tela = abrir([beneficio('a', 'f1')]).componentInstance;

    tela.editar(tela.beneficiosDaFase()[0]);
    tela.edicaoFaseId.set('f2');
    tela.salvarEdicao();
    http.expectOne(`${API}/professor/beneficios/a`).flush(beneficio('a', 'f2'));

    expect(tela.editandoId()).toBeNull();
    expect(tela.beneficiosDaFase()).toEqual([]);
    expect(tela.quantidadeNaFase('f2')).toBe(1);
  });

  it('erro ao salvar a edicao mantem o formulario aberto com a mensagem do servidor', () => {
    const tela = abrir([beneficio('a', 'f1')]).componentInstance;

    tela.editar(tela.beneficiosDaFase()[0]);
    tela.salvarEdicao();
    http
      .expectOne(`${API}/professor/beneficios/a`)
      .flush({ detail: 'Fase nao encontrada.' }, { status: 400, statusText: 'Bad Request' });

    expect(tela.editandoId()).toBe('a');
    expect(tela.erro()).toBe('Fase nao encontrada.');
  });

  it('excluir so acontece depois da confirmacao', () => {
    const tela = abrir([beneficio('a', 'f1')]).componentInstance;

    tela.pedirConfirmacaoDeExclusao(tela.beneficiosDaFase()[0]);
    http.expectNone(`${API}/professor/beneficios/a`);

    tela.confirmarExclusao();
    http.expectOne((pedido) => pedido.method === 'DELETE' && pedido.url === `${API}/professor/beneficios/a`).flush(null);

    expect(tela.beneficios()).toEqual([]);
  });

  // JC0081: beneficio ja concedido so pode ser desativado; a tela nao oferece o resto.
  it('beneficio ja concedido mostra a contagem e esconde editar, anexar e excluir', () => {
    const concedido = { ...beneficio('a', 'f1'), quantidadeDeConcessoes: 2 };
    const fixture = abrir([concedido]);
    const cartao: HTMLElement = fixture.nativeElement.querySelector('.jc-beneficio__acoes');

    expect(fixture.nativeElement.textContent).toContain('Concedido a 2 alunos.');
    expect(cartao.textContent).toContain('Desativar');
    expect(cartao.textContent).not.toContain('Editar');
    expect(cartao.textContent).not.toContain('Excluir');
    expect(cartao.querySelector('.jc-anexar')).toBeNull();
  });

  // --- quem recebeu e o uso (RF78) ---

  it('ver quem recebeu carrega a lista so ao abrir, e fecha no segundo clique', () => {
    const concedido = { ...beneficio('a', 'f1'), quantidadeDeConcessoes: 1 };
    const tela = abrir([concedido]).componentInstance;

    tela.alternarConcessoes(concedido);
    http.expectOne(`${API}/professor/beneficios/a/concessoes`).flush([concessao('c1', null, true)]);
    expect(tela.concessoes().length).toBe(1);

    tela.alternarConcessoes(concedido);
    expect(tela.concessoesDeId()).toBeNull();
  });

  it('marcar como utilizado troca so aquela linha', () => {
    const concedido = { ...beneficio('a', 'f1'), quantidadeDeConcessoes: 2 };
    const tela = abrir([concedido]).componentInstance;
    tela.alternarConcessoes(concedido);
    http
      .expectOne(`${API}/professor/beneficios/a/concessoes`)
      .flush([concessao('c1', null, true), concessao('c2', null, true)]);

    tela.marcarUso(concedido, tela.concessoes()[0]);
    http
      .expectOne(`${API}/professor/beneficios/a/concessoes/c1/uso`)
      .flush(concessao('c1', '2026-09-28T12:00:00Z', true));

    expect(tela.concessoes()[0].utilizadoEm).toBe('2026-09-28T12:00:00Z');
    expect(tela.concessoes()[1].utilizadoEm).toBeNull();
  });

  it('aluno fora das turmas do professor aparece sem botao, com o motivo', () => {
    const concedido = { ...beneficio('a', 'f1'), quantidadeDeConcessoes: 1 };
    const fixture = abrir([concedido]);
    fixture.componentInstance.alternarConcessoes(concedido);
    http.expectOne(`${API}/professor/beneficios/a/concessoes`).flush([concessao('c1', null, false)]);
    fixture.detectChanges();

    const linha: HTMLElement = fixture.nativeElement.querySelector('.jc-concessoes__item');
    expect(linha.textContent).toContain('Não está mais em uma turma sua');
    expect(linha.textContent).not.toContain('Marcar como utilizado');
  });

  // --- resgate pelo WhatsApp (RF84) ---

  it('sem numero cadastrado, a opcao de resgate fica desabilitada com o caminho', () => {
    const fixture = abrir([beneficio('a', 'f1')]);
    http.expectOne(`${API}/usuarios/eu/whatsapp`).flush({ telefone: null });
    fixture.detectChanges();

    const caixa: HTMLInputElement = fixture.nativeElement.querySelector('.jc-resgate input');
    expect(caixa.disabled).toBeTrue();
    expect(fixture.nativeElement.querySelector('.jc-resgate__ajuda').textContent).toContain('Configurações');
  });

  it('com numero, ligar o resgate troca o beneficio na lista', () => {
    const fixture = abrir([beneficio('a', 'f1')]);
    http.expectOne(`${API}/usuarios/eu/whatsapp`).flush({ telefone: '5541999998888' });
    const tela = fixture.componentInstance;

    tela.alternarResgatePorWhatsapp(tela.beneficiosDaFase()[0]);
    http
      .expectOne(`${API}/professor/beneficios/a/resgate-por-whatsapp`)
      .flush({ ...beneficio('a', 'f1'), resgatePorWhatsapp: true });

    expect(tela.beneficiosDaFase()[0].resgatePorWhatsapp).toBeTrue();
  });
});

function concessao(concessaoId: string, utilizadoEm: string | null, podeMarcar: boolean): ConcessaoDoBeneficio {
  return {
    concessaoId,
    alunoId: 'aluno-' + concessaoId,
    nomeDoAluno: 'Aluno ' + concessaoId,
    emailDoAluno: concessaoId + '@ufpr.br',
    concedidoEm: '2026-09-20T12:00:00Z',
    utilizadoEm,
    podeMarcar,
  };
}

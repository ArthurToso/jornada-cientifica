import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideRouter } from '@angular/router';

import { Turmas } from './turmas';
import { AlunoNaTurma, DetalheTurma, Turma } from '../../../nucleo/modelos';

describe('Turmas', () => {
  let tela: Turmas;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Turmas],
      providers: [provideHttpClient(), provideRouter([])],
    }).compileComponents();

    // Sem detectChanges de proposito: ngOnInit so roda na primeira deteccao de
    // mudanca, e aqui queremos o componente sem nenhuma chamada HTTP disparada.
    tela = TestBed.createComponent(Turmas).componentInstance;
  });

  it('so libera a criacao com nome, codigo e periodo preenchidos', () => {
    expect(tela.podeCriar()).toBeFalse();

    tela.nome.set('Metodologia Científica');
    tela.codigo.set('TADS-MC-2026-1');
    expect(tela.podeCriar()).toBeFalse();

    tela.periodo.set('2026/1');
    expect(tela.podeCriar()).toBeTrue();
  });

  it('nao aceita campo so com espacos', () => {
    tela.nome.set('   ');
    tela.codigo.set('TADS-MC-2026-1');
    tela.periodo.set('2026/1');

    expect(tela.podeCriar()).toBeFalse();
  });

  it('so libera a matricula com e-mail preenchido', () => {
    expect(tela.podeMatricular()).toBeFalse();

    tela.emailDoAluno.set('aluno1@ufpr.br');

    expect(tela.podeMatricular()).toBeTrue();
  });

  it('fechar o formulario limpa o que estava digitado', () => {
    tela.nome.set('Metodologia Científica');
    tela.codigo.set('TADS-MC-2026-1');
    tela.periodo.set('2026/1');
    tela.abrirFormulario();

    tela.fecharFormulario();

    expect(tela.formularioAberto()).toBeFalse();
    expect(tela.nome()).toBe('');
    expect(tela.codigo()).toBe('');
    expect(tela.periodo()).toBe('');
  });

  it('lista os alunos da turma aberta', () => {
    tela.detalhe.set(detalhe([aluno('a1', 'Aluno Um'), aluno('a2', 'Aluno Dois')]));

    expect(tela.alunos().length).toBe(2);
    expect(tela.alunos()[0].nomeCompleto).toBe('Aluno Um');
  });

  it('sem turma aberta, a lista de alunos e vazia em vez de quebrar', () => {
    expect(tela.detalhe()).toBeNull();
    expect(tela.alunos()).toEqual([]);
  });

  /**
   * Desmatricular tira o acesso do aluno a jornada inteira, entao o clique nao pode
   * disparar a chamada direto — ele so marca quem sera desmatriculado.
   */
  it('pedir a saida de um aluno apenas arma a confirmacao', () => {
    const alvo = aluno('a1', 'Aluno Um');

    tela.pedirConfirmacaoDeSaida(alvo);

    expect(tela.alunoParaDesmatricular()).toBe(alvo);
    expect(tela.desmatriculandoId()).toBeNull();
  });

  it('cancelar desarma a confirmacao', () => {
    tela.pedirConfirmacaoDeSaida(aluno('a1', 'Aluno Um'));

    tela.cancelarSaida();

    expect(tela.alunoParaDesmatricular()).toBeNull();
  });

  it('trocar de turma limpa o e-mail digitado e as mensagens da anterior', () => {
    tela.lista.set([turma('t1'), turma('t2')]);
    tela.emailDoAluno.set('aluno1@ufpr.br');
    tela.erro.set('erro antigo');
    tela.sucesso.set('sucesso antigo');

    tela.selecionarTurma('t2');

    expect(tela.turmaSelecionadaId()).toBe('t2');
    expect(tela.emailDoAluno()).toBe('');
    expect(tela.erro()).toBeNull();
    expect(tela.sucesso()).toBeNull();
  });
});

function turma(id: string): Turma {
  return {
    id,
    nome: 'Metodologia Científica',
    codigo: 'TADS-MC-2026-1',
    periodo: '2026/1',
    quantidadeDeAlunos: 2,
    criadaEm: '2026-09-10T12:00:00Z',
  };
}

function detalhe(alunos: AlunoNaTurma[]): DetalheTurma {
  return {
    id: 't1',
    nome: 'Metodologia Científica',
    codigo: 'TADS-MC-2026-1',
    periodo: '2026/1',
    criadaEm: '2026-09-10T12:00:00Z',
    alunos,
  };
}

function aluno(alunoId: string, nomeCompleto: string): AlunoNaTurma {
  return {
    alunoId,
    nomeCompleto,
    emailInstitucional: `${alunoId}@ufpr.br`,
    matriculadoEm: '2026-09-10T12:00:00Z',
  };
}

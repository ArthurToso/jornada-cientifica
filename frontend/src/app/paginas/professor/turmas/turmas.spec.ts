import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter } from '@angular/router';

import { Turmas } from './turmas';
import { AlunoNaTurma, AlunoSemTurma, DetalheTurma, Turma } from '../../../nucleo/modelos';

describe('Turmas', () => {
  let tela: Turmas;
  let http: HttpTestingController;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Turmas],
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    }).compileComponents();

    http = TestBed.inject(HttpTestingController);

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

  it('trocar de turma limpa as mensagens da anterior', () => {
    tela.lista.set([turma('t1'), turma('t2')]);
    tela.erro.set('erro antigo');
    tela.sucesso.set('sucesso antigo');

    tela.selecionarTurma('t2');

    expect(tela.turmaSelecionadaId()).toBe('t2');
    expect(tela.erro()).toBeNull();
    expect(tela.sucesso()).toBeNull();
  });

  // --- alunos sem turma (RF75) -------------------------------------------

  it('sem busca, mostra todos os alunos sem turma', () => {
    tela.alunosSemTurma.set([semTurma('a1', 'Ana Souza'), semTurma('a2', 'Bruno Lima')]);

    expect(tela.alunosSemTurmaFiltrados().length).toBe(2);
  });

  it('busca pelo nome sem diferenciar maiuscula nem acento', () => {
    tela.alunosSemTurma.set([semTurma('a1', 'João Pereira'), semTurma('a2', 'Bruno Lima')]);

    tela.busca.set('  JOAO ');

    expect(tela.alunosSemTurmaFiltrados().map((aluno) => aluno.alunoId)).toEqual(['a1']);
  });

  it('busca tambem pelo e-mail', () => {
    tela.alunosSemTurma.set([semTurma('a1', 'Ana Souza'), semTurma('a2', 'Bruno Lima')]);

    tela.busca.set('a2@');

    expect(tela.alunosSemTurmaFiltrados().map((aluno) => aluno.alunoId)).toEqual(['a2']);
  });

  it('matricular tira o aluno da lista e o poe na turma sem recarregar a pagina', () => {
    tela.turmaSelecionadaId.set('t1');
    tela.lista.set([turma('t1')]);
    const alvo = semTurma('a1', 'Ana Souza');
    tela.alunosSemTurma.set([alvo, semTurma('a2', 'Bruno Lima')]);

    tela.matricular(alvo);

    const post = http.expectOne('http://localhost:8080/api/professor/turmas/t1/matriculas');
    expect(post.request.body).toEqual({ alunoId: 'a1' });
    post.flush(matricula('a1', 'Ana Souza'));

    expect(tela.alunosSemTurma().map((aluno) => aluno.alunoId)).toEqual(['a2']);
    expect(tela.lista()[0].quantidadeDeAlunos).toBe(3);
    expect(tela.sucesso()).toContain('Ana Souza');
    // O detalhe da turma e recarregado para o aluno aparecer em "Quem esta matriculado".
    http.expectOne('http://localhost:8080/api/professor/turmas/t1').flush(detalhe([aluno('a1', 'Ana Souza')]));
    expect(tela.alunos().length).toBe(1);
  });

  /**
   * Outro professor matriculou o aluno antes: o servidor responde 409 com o texto
   * pronto, e a lista daqui, que estava velha, e recarregada.
   */
  it('no 409 mostra a mensagem do servidor e recarrega a lista', () => {
    tela.turmaSelecionadaId.set('t1');
    const alvo = semTurma('a1', 'Ana Souza');
    tela.alunosSemTurma.set([alvo]);

    tela.matricular(alvo);

    http.expectOne('http://localhost:8080/api/professor/turmas/t1/matriculas').flush(
      { detail: 'Este aluno acabou de ser matriculado em outra turma. A lista foi atualizada.' },
      { status: 409, statusText: 'Conflict' },
    );

    expect(tela.erro()).toContain('outra turma');
    expect(tela.matriculandoId()).toBeNull();
    http.expectOne('http://localhost:8080/api/professor/turmas/alunos-sem-turma').flush([]);
    expect(tela.alunosSemTurma()).toEqual([]);
  });
});

function semTurma(alunoId: string, nomeCompleto: string): AlunoSemTurma {
  return { alunoId, nomeCompleto, emailInstitucional: `${alunoId}@ufpr.br` };
}

function matricula(alunoId: string, nomeDoAluno: string) {
  return {
    id: 'm1',
    turmaId: 't1',
    alunoId,
    nomeDoAluno,
    emailDoAluno: `${alunoId}@ufpr.br`,
    estado: 'ATIVA',
    matriculadoEm: '2026-09-26T12:00:00Z',
  };
}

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

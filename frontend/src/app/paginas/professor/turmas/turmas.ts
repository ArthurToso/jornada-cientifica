import { HttpErrorResponse } from '@angular/common/http';
import { ChangeDetectionStrategy, Component, OnInit, computed, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';

import { Botao } from '../../../compartilhado/botao/botao';
import { iniciaisDoNome } from '../../../compartilhado/iniciais';
import { CampoLinha } from '../../../compartilhado/campo-linha/campo-linha';
import { Cartao } from '../../../compartilhado/cartao/cartao';
import { AlunoNaTurma, AlunoSemTurma, DetalheTurma, Turma } from '../../../nucleo/modelos';
import { TurmaService } from '../../../nucleo/turma-service';
import { Icone } from '../../../compartilhado/icone/icone';
import { Aviso } from '../../../compartilhado/aviso/aviso';
import { Modal } from '../../../compartilhado/modal/modal';
import { CabecalhoTela } from '../../../compartilhado/cabecalho-tela/cabecalho-tela';
import { Vazio } from '../../../compartilhado/vazio/vazio';

/**
 * Gestao das turmas do professor: criar, ver quem esta matriculado, matricular e
 * desmatricular. RF03.
 *
 * Esta tela e o que faz o resto do sistema funcionar para um aluno novo. Desde o
 * ADR-006, sem matricula ativa o aluno nao tem jornada — entao quem nao aparece aqui
 * nao consegue usar a plataforma.
 *
 * O professor matricula escolhendo o aluno no cartao "Alunos sem turma" (RF75),
 * e nao digitando o e-mail. A lista e a mesma para todos os professores; por isso
 * outro professor pode matricular o aluno enquanto ela esta aberta aqui. O servidor
 * responde 409 com o texto pronto, a tela o exibe e recarrega a lista.
 */
@Component({
  selector: 'jc-turmas',
  imports: [Cartao, Botao, CampoLinha, DatePipe, Icone, Aviso, Modal, CabecalhoTela, Vazio],
  templateUrl: './turmas.html',
  styleUrl: './turmas.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class Turmas implements OnInit {
  private readonly turmas = inject(TurmaService);

  readonly lista = signal<Turma[]>([]);
  readonly turmaSelecionadaId = signal<string | null>(null);
  readonly detalhe = signal<DetalheTurma | null>(null);

  readonly carregando = signal(true);
  readonly carregandoDetalhe = signal(false);
  readonly criando = signal(false);
  readonly desmatriculandoId = signal<string | null>(null);

  /** Alunos sem matricula ativa (RF75). Nao depende da turma aberta. */
  readonly alunosSemTurma = signal<AlunoSemTurma[]>([]);
  readonly carregandoSemTurma = signal(true);
  readonly busca = signal('');
  /** Aluno da lista cujo botao Matricular esta girando. */
  readonly matriculandoId = signal<string | null>(null);

  readonly erro = signal<string | null>(null);
  readonly sucesso = signal<string | null>(null);

  /** Formulario de nova turma, aberto sob demanda para nao poluir a tela. */
  readonly formularioAberto = signal(false);
  /** Iniciais do avatar de cada aluno na lista (canvas Turmas). */
  readonly iniciais = iniciaisDoNome;

  readonly nome = signal('');
  readonly codigo = signal('');
  readonly periodo = signal('');

  /** Aluno que o professor pediu para desmatricular e ainda nao confirmou. */
  readonly alunoParaDesmatricular = signal<AlunoNaTurma | null>(null);

  readonly podeCriar = computed(
    () =>
      this.nome().trim().length > 0 &&
      this.codigo().trim().length > 0 &&
      this.periodo().trim().length > 0,
  );

  readonly alunos = computed<AlunoNaTurma[]>(() => this.detalhe()?.alunos ?? []);

  /**
   * A busca e feita aqui, sobre a lista ja carregada, e nao no servidor: com a escala
   * do projeto (RNF: 100 usuarios) a lista inteira cabe na tela, e filtrar a cada
   * tecla sem nova requisicao e mais simples e mais rapido.
   */
  readonly alunosSemTurmaFiltrados = computed<AlunoSemTurma[]>(() => {
    const termo = normalizar(this.busca().trim());
    if (termo.length === 0) {
      return this.alunosSemTurma();
    }
    return this.alunosSemTurma().filter(
      (aluno) =>
        normalizar(aluno.nomeCompleto).includes(termo) ||
        normalizar(aluno.emailInstitucional).includes(termo),
    );
  });

  ngOnInit(): void {
    this.carregar();
    this.carregarAlunosSemTurma();
  }

  // --- lista de turmas ---------------------------------------------------

  selecionarTurma(turmaId: string): void {
    this.turmaSelecionadaId.set(turmaId);
    this.erro.set(null);
    this.sucesso.set(null);
    this.carregarDetalhe(turmaId);
  }

  // --- criar turma -------------------------------------------------------

  abrirFormulario(): void {
    this.formularioAberto.set(true);
    this.erro.set(null);
    this.sucesso.set(null);
  }

  fecharFormulario(): void {
    this.formularioAberto.set(false);
    this.nome.set('');
    this.codigo.set('');
    this.periodo.set('');
  }



  criarTurma(): void {
    if (!this.podeCriar()) {
      return;
    }

    this.criando.set(true);
    this.erro.set(null);
    this.sucesso.set(null);

    this.turmas.criar(this.nome().trim(), this.codigo().trim(), this.periodo().trim()).subscribe({
      next: (criada) => {
        this.criando.set(false);
        this.fecharFormulario();
        // A nova turma entra no topo: o backend lista da mais recente para a mais
        // antiga, e a tela mantem a mesma ordem sem refazer a consulta.
        this.lista.set([criada, ...this.lista()]);
        // Abrir a turma ANTES de escrever a mensagem: selecionarTurma limpa erro e
        // sucesso (e o que se espera ao trocar de turma), e na ordem inversa ela
        // apagaria o aviso que acabamos de dar.
        this.selecionarTurma(criada.id);
        this.sucesso.set(`Turma ${criada.codigo} criada. Agora matricule os alunos.`);
      },
      error: (erro: unknown) => {
        this.criando.set(false);
        this.erro.set(mensagemDeErro(erro, 'Não foi possível criar a turma.'));
      },
    });
  }

  // --- matricular --------------------------------------------------------

  /** Matricula na turma aberta um aluno da lista de sem turma. RF03, RF75. */
  matricular(aluno: AlunoSemTurma): void {
    const turmaId = this.turmaSelecionadaId();
    if (turmaId === null || this.matriculandoId() !== null) {
      return;
    }

    this.matriculandoId.set(aluno.alunoId);
    this.erro.set(null);
    this.sucesso.set(null);

    this.turmas.matricular(turmaId, aluno.alunoId).subscribe({
      next: (matricula) => {
        this.matriculandoId.set(null);
        this.tirarDaListaDeSemTurma(aluno.alunoId);
        this.sucesso.set(`${matricula.nomeDoAluno} entrou na turma e já pode começar a jornada.`);
        this.carregarDetalhe(turmaId);
        this.atualizarContagem(turmaId, 1);
      },
      error: (erro: unknown) => {
        this.matriculandoId.set(null);
        this.erro.set(mensagemDeErro(erro, 'Não foi possível matricular o aluno.'));
        // Num 409 a lista daqui esta velha: outro professor matriculou o aluno
        // enquanto ela estava aberta. Recarregar tira quem ja tem turma.
        this.carregarAlunosSemTurma();
      },
    });
  }

  // --- desmatricular -----------------------------------------------------

  /**
   * Desmatricular nao apaga nada, mas TIRA o acesso: o aluno perde a jornada até ser
   * matriculado de novo. A confirmacao existe por isso, e nao por risco de perder
   * dado — o que ele escreveu continua todo no banco.
   */
  pedirConfirmacaoDeSaida(aluno: AlunoNaTurma): void {
    this.alunoParaDesmatricular.set(aluno);
  }

  cancelarSaida(): void {
    this.alunoParaDesmatricular.set(null);
  }

  confirmarSaida(): void {
    const turmaId = this.turmaSelecionadaId();
    const aluno = this.alunoParaDesmatricular();
    if (turmaId === null || aluno === null) {
      return;
    }

    this.alunoParaDesmatricular.set(null);
    this.desmatriculandoId.set(aluno.alunoId);
    this.erro.set(null);
    this.sucesso.set(null);

    this.turmas.desmatricular(turmaId, aluno.alunoId).subscribe({
      next: () => {
        this.desmatriculandoId.set(null);
        this.sucesso.set(`${aluno.nomeCompleto} saiu da turma. O trabalho dele continua guardado.`);
        this.carregarDetalhe(turmaId);
        this.atualizarContagem(turmaId, -1);
        // Sem matricula ativa, ele volta a ser um aluno sem turma.
        this.carregarAlunosSemTurma();
      },
      error: (erro: unknown) => {
        this.desmatriculandoId.set(null);
        this.erro.set(mensagemDeErro(erro, 'Não foi possível desmatricular o aluno.'));
      },
    });
  }

  // --- apoio -------------------------------------------------------------

  /**
   * Corrige o contador do cartao da turma sem refazer GET /professor/turmas. A lista
   * inteira so seria recarregada para mudar um numero que ja sabemos.
   */
  private atualizarContagem(turmaId: string, variacao: number): void {
    this.lista.set(
      this.lista().map((turma) => {
        if (turma.id !== turmaId) {
          return turma;
        }
        return { ...turma, quantidadeDeAlunos: turma.quantidadeDeAlunos + variacao };
      }),
    );
  }

  /** Tira o aluno recem-matriculado da lista local, sem nova requisicao. */
  tirarDaListaDeSemTurma(alunoId: string): void {
    this.alunosSemTurma.set(this.alunosSemTurma().filter((aluno) => aluno.alunoId !== alunoId));
  }

  private carregarAlunosSemTurma(): void {
    this.carregandoSemTurma.set(true);
    this.turmas.listarAlunosSemTurma().subscribe({
      next: (alunos) => {
        this.alunosSemTurma.set(alunos);
        this.carregandoSemTurma.set(false);
      },
      error: () => {
        this.carregandoSemTurma.set(false);
        this.erro.set('Não foi possível carregar os alunos sem turma.');
      },
    });
  }

  private carregarDetalhe(turmaId: string): void {
    this.carregandoDetalhe.set(true);
    this.turmas.obterDetalhe(turmaId).subscribe({
      next: (detalhe) => {
        this.detalhe.set(detalhe);
        this.carregandoDetalhe.set(false);
      },
      error: () => {
        this.carregandoDetalhe.set(false);
        this.erro.set('Não foi possível carregar os alunos desta turma.');
      },
    });
  }

  private carregar(): void {
    this.carregando.set(true);

    this.turmas.listarMinhasTurmas().subscribe({
      next: (turmas) => {
        this.lista.set(turmas);

        if (this.turmaSelecionadaId() === null && turmas.length > 0) {
          this.turmaSelecionadaId.set(turmas[0].id);
          this.carregarDetalhe(turmas[0].id);
        }

        this.carregando.set(false);
      },
      error: () => {
        this.erro.set('Não foi possível carregar suas turmas.');
        this.carregando.set(false);
      },
    });
  }
}

/**
 * O servidor manda o texto pronto em `detail` (RFC 7807) e ele é mais específico do
 * que qualquer frase genérica daqui — "este aluno já está matriculado na turma X"
 * diz o que fazer; "não foi possível matricular" não diz nada.
 */
/**
 * Minusculas e sem acento, para "joao" achar "João". O NFD separa cada letra
 * acentuada em letra + acento, e a faixa U+0300–U+036F e a dos acentos soltos.
 */
function normalizar(texto: string): string {
  return texto.normalize('NFD').replace(/[̀-ͯ]/g, '').toLowerCase();
}

function mensagemDeErro(erro: unknown, padrao: string): string {
  if (erro instanceof HttpErrorResponse && typeof erro.error?.detail === 'string') {
    return erro.error.detail;
  }
  return padrao;
}

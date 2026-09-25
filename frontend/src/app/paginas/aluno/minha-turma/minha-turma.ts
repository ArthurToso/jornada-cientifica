import { ChangeDetectionStrategy, Component, OnInit, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';

import { Cartao } from '../../../compartilhado/cartao/cartao';
import { TurmaDoAluno } from '../../../nucleo/modelos';
import { TurmaService } from '../../../nucleo/turma-service';
import { Aviso } from '../../../compartilhado/aviso/aviso';
import { CabecalhoTela } from '../../../compartilhado/cabecalho-tela/cabecalho-tela';
import { Vazio } from '../../../compartilhado/vazio/vazio';

/**
 * A turma do aluno e quem o avalia. RF03.
 *
 * Sem a lista de colegas de propósito: o aluno só enxerga a própria jornada
 * (regra 6), e o backend nem devolve os outros nomes por esta rota.
 *
 * A lista vem do servidor com zero ou um item — o aluno só pode ter uma matrícula
 * ativa por vez. A tela trata como lista mesmo assim, porque é o que a API devolve;
 * transformar em objeto único aqui esconderia a forma do contrato.
 *
 * Lista vazia é um caso que quase não acontece: quem está sem turma nem chega até
 * aqui, o interceptor o leva para /sem-turma antes. Fica coberto porque este endpoint
 * responde 200 com `[]`, e não 409 como os de /api/jornada.
 */
@Component({
  selector: 'jc-minha-turma',
  imports: [Cartao, DatePipe, Aviso, CabecalhoTela, Vazio],
  templateUrl: './minha-turma.html',
  styleUrl: './minha-turma.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class MinhaTurma implements OnInit {
  private readonly turmas = inject(TurmaService);

  readonly lista = signal<TurmaDoAluno[]>([]);
  readonly carregando = signal(true);
  readonly erro = signal<string | null>(null);

  ngOnInit(): void {
    this.turmas.listarTurmasDoAluno().subscribe({
      next: (turmas) => {
        this.lista.set(turmas);
        this.carregando.set(false);
      },
      error: () => {
        this.erro.set('Não foi possível carregar sua turma.');
        this.carregando.set(false);
      },
    });
  }
}

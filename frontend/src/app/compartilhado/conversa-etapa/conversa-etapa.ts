import { ChangeDetectionStrategy, Component, computed, input } from '@angular/core';
import { DatePipe } from '@angular/common';

import { BadgeEstado } from '../badge-estado/badge-estado';
import { ProducaoSubmissao } from '../producao-submissao/producao-submissao';
import { SubmissaoNoHistorico } from '../../nucleo/modelos';
import { Icone } from '../icone/icone';
import { Avatar } from '../avatar/avatar';

/**
 * Historico de uma etapa desenhado como conversa: cada versao que o aluno
 * enviou, seguida do parecer que o professor deixou naquela versao.
 *
 * O componente nao ordena nada e nao decide qual e a versao vigente. Quem usa
 * escolhe a ordem — a tela de escrita passa em ordem cronologica, para a
 * conversa terminar no ultimo parecer logo acima do campo de escrita; a tela de
 * historico passa da mais recente para a mais antiga. O `valorDoMomento` ja vem
 * resolvido pelo backend (regra 4 do CLAUDE.md), aqui ele so e exibido.
 *
 * Os tres textos abaixo sao entrada porque a mesma conversa e lida dos dois
 * lados: para o aluno quem fala e "Você" e quem responde e "Professor"; na tela
 * de avaliacao os papeis se invertem e quem le e o professor.
 */
@Component({
  selector: 'jc-conversa-etapa',
  imports: [Avatar, BadgeEstado, DatePipe, ProducaoSubmissao, Icone],
  templateUrl: './conversa-etapa.html',
  styleUrl: './conversa-etapa.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ConversaEtapa {
  readonly submissoes = input.required<SubmissaoNoHistorico[]>();

  /** Nome de quem escreveu a submissao, na fala de cima de cada troca. */
  readonly autorAluno = input('Você');

  /** Nome de quem escreveu o parecer, na fala de baixo de cada troca. */
  readonly autorProfessor = input('Professor');

  /** Linha exibida na troca em que a submissao ainda nao recebeu parecer. */
  readonly avisoSemParecer = input('Aguardando a avaliação do professor.');

  /*
   * Nomes de verdade, so para as iniciais dos avatares. Sao separados de autorAluno e
   * autorProfessor porque o rotulo pode ser "Você" enquanto o avatar precisa do nome.
   * Sem nome, o avatar usa o proprio rotulo ("Professor" vira "P").
   */
  readonly nomeAluno = input<string | null>(null);
  readonly nomeProfessor = input<string | null>(null);

  /**
   * Id do aluno, para a foto de perfil no avatar (JC0064). O do professor vem em cada
   * parecer (feedback.professorId). Sem id, o avatar mostra so as iniciais.
   */
  readonly alunoId = input<string | null>(null);

  readonly nomeDoAvatarAluno = computed(() => this.nomeAluno() ?? this.autorAluno());
  readonly nomeDoAvatarProfessor = computed(() => this.nomeProfessor() ?? this.autorProfessor());
}

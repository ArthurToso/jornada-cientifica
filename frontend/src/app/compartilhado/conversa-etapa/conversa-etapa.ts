import { ChangeDetectionStrategy, Component, input } from '@angular/core';
import { DatePipe } from '@angular/common';

import { BadgeEstado } from '../badge-estado/badge-estado';
import { SubmissaoNoHistorico } from '../../nucleo/modelos';

/**
 * Historico de uma etapa desenhado como conversa: cada versao que o aluno
 * enviou, seguida do parecer que o professor deixou naquela versao.
 *
 * O componente nao ordena nada e nao decide qual e a versao vigente. Quem usa
 * escolhe a ordem — a tela de escrita passa em ordem cronologica, para a
 * conversa terminar no ultimo parecer logo acima do campo de escrita; a tela de
 * historico passa da mais recente para a mais antiga. O `valorDoMomento` ja vem
 * resolvido pelo backend (regra 4 do CLAUDE.md), aqui ele so e exibido.
 */
@Component({
  selector: 'jc-conversa-etapa',
  imports: [BadgeEstado, DatePipe],
  templateUrl: './conversa-etapa.html',
  styleUrl: './conversa-etapa.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ConversaEtapa {
  readonly submissoes = input.required<SubmissaoNoHistorico[]>();
}

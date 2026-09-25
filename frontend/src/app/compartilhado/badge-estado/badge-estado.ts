import { ChangeDetectionStrategy, Component, computed, input } from '@angular/core';

import { EstadoEtapa } from '../../nucleo/modelos';
import { Icone, NomeIcone } from '../icone/icone';

/**
 * Pilula com o estado da etapa. Traduz o enum do backend para o texto que o
 * aluno le — a traducao mora aqui e em nenhum outro lugar.
 */
@Component({
  selector: 'jc-badge-estado',
  imports: [Icone],
  templateUrl: './badge-estado.html',
  styleUrl: './badge-estado.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class BadgeEstado {
  readonly estado = input.required<EstadoEtapa>();

  readonly rotulo = computed(() => {
    switch (this.estado()) {
      case 'NAO_INICIADA':
        return 'Não iniciada';
      case 'EM_ANDAMENTO':
        return 'Em andamento';
      case 'EM_ANALISE':
        return 'Em análise';
      case 'APROVADA':
        return 'Aprovado';
      case 'REVISAO_NECESSARIA':
        return 'Revisão necessária';
    }
  });

  /**
   * Icone de cada estado (design.md secao 4). "Nao iniciada" e "Em andamento" nao tem
   * icone: o texto basta, e o icone fica para quem pede atencao ou marca um resultado.
   */
  readonly icone = computed<NomeIcone | null>(() => {
    switch (this.estado()) {
      case 'APROVADA':
        return 'check';
      case 'REVISAO_NECESSARIA':
        return 'alerta';
      case 'EM_ANALISE':
        return 'relogio';
      default:
        return null;
    }
  });
}

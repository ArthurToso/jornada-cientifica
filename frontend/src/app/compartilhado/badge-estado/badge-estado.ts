import { ChangeDetectionStrategy, Component, computed, input } from '@angular/core';

import { EstadoEtapa } from '../../nucleo/modelos';

/**
 * Pilula com o estado da etapa. Traduz o enum do backend para o texto que o
 * aluno le — a traducao mora aqui e em nenhum outro lugar.
 */
@Component({
  selector: 'jc-badge-estado',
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

  readonly icone = computed(() => {
    switch (this.estado()) {
      case 'APROVADA':
        return '✓';
      case 'REVISAO_NECESSARIA':
        return '!';
      case 'EM_ANALISE':
        return '⏳';
      default:
        return '•';
    }
  });
}

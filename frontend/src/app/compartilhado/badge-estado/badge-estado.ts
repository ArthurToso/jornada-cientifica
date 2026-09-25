import { ChangeDetectionStrategy, Component, computed, input } from '@angular/core';

import { EstadoEtapa } from '../../nucleo/modelos';
import { Icone, NomeIcone } from '../icone/icone';

/**
 * O texto que o aluno le para cada estado da etapa. A traducao mora aqui e em nenhum
 * outro lugar: o selo abaixo usa esta funcao, e quem precisa do texto sem o selo (a
 * tela da fase, ao explicar de qual aprovacao uma etapa depende) tambem.
 */
export function rotuloDoEstado(estado: EstadoEtapa): string {
  switch (estado) {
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
}

/** Pilula com o estado da etapa, com o texto de rotuloDoEstado. */
@Component({
  selector: 'jc-badge-estado',
  imports: [Icone],
  templateUrl: './badge-estado.html',
  styleUrl: './badge-estado.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class BadgeEstado {
  readonly estado = input.required<EstadoEtapa>();

  readonly rotulo = computed(() => rotuloDoEstado(this.estado()));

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

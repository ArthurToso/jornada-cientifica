import { ChangeDetectionStrategy, Component, input } from '@angular/core';

import { Icone } from '../icone/icone';

export type EstadoPasso = 'CONCLUIDO' | 'ATUAL' | 'PENDENTE';

export interface PassoStepper {
  rotulo: string;
  estado: EstadoPasso;
}

/**
 * Indicador dos passos da fase: assistir a missao (quando ligada, JC0128), produzir e
 * receber feedback.
 * O componente so desenha — quem decide o estado de cada passo e a tela, a
 * partir do estado da etapa que veio do backend.
 */
@Component({
  selector: 'jc-stepper',
  imports: [Icone],
  templateUrl: './stepper.html',
  styleUrl: './stepper.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class Stepper {
  readonly passos = input.required<PassoStepper[]>();
}

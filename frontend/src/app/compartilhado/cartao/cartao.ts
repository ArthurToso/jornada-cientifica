import { ChangeDetectionStrategy, Component, input } from '@angular/core';

/**
 * Superficie branca com borda e raio de 16px, base de quase toda tela do
 * prototipo. `rotulo` e a linha em caixa alta do topo ("RECOMPENSA DA FASE").
 */
@Component({
  selector: 'jc-cartao',
  templateUrl: './cartao.html',
  styleUrl: './cartao.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class Cartao {
  readonly rotulo = input<string | null>(null);
  readonly titulo = input<string | null>(null);
  readonly destacado = input(false);
}

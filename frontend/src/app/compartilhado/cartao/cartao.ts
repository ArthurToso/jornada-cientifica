import { ChangeDetectionStrategy, Component, input } from '@angular/core';

/**
 * Card do sistema (design.md secao 8): painel do tema, borda de 1px, raio de 20px.
 * `rotulo` e a linha em caixa alta do topo ("RECOMPENSA DA FASE").
 *
 * Variantes: `destacado` e a posicao atual (borda turquesa com brilho); `bloqueado`
 * e o que ainda nao abriu (painel fraco, borda tracejada).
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
  readonly bloqueado = input(false);
}

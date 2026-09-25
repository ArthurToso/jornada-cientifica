import { ChangeDetectionStrategy, Component, input } from '@angular/core';

import { Icone, NomeIcone } from '../icone/icone';

/**
 * Estado vazio de um bloco inteiro (design.md secao 8): icone num circulo, titulo e um
 * texto de apoio que entra por projecao. Mesmo desenho em todas as telas — antes cada
 * uma escrevia o seu "nada aqui" de um jeito.
 *
 * `positivo` pinta o circulo de verde: "nenhuma producao aguardando" e uma boa noticia,
 * e nao so ausencia. Frases curtas dentro de listas ("Nenhum anexo") continuam texto.
 */
@Component({
  selector: 'jc-vazio',
  imports: [Icone],
  templateUrl: './vazio.html',
  styleUrl: './vazio.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class Vazio {
  readonly titulo = input.required<string>();
  readonly icone = input<NomeIcone>('info');
  readonly positivo = input(false);
}

import { ChangeDetectionStrategy, Component, computed, input } from '@angular/core';

import { Icone } from '../../../compartilhado/icone/icone';
import { PosicaoDaFrase } from '../../../nucleo/modelos';
import { contarConquistadas, montarEspacos } from './espacos-da-frase';

/**
 * Faixa "Frase da jornada" no dashboard, entre o mapa e os cards (RF89, canvas, opcao A).
 * Cada fase concluida revela o trecho dela; a atual mostra "? ? ?" e as seguintes, o
 * cadeado.
 *
 * Diferente do mapa, esta faixa NAO e aria-hidden: os trechos ganhos so existem aqui.
 * Cada espaco leva o estado escrito (a legenda), entao o leitor de tela le "ideias,
 * Fase 2 · conquistada" sem depender da cor.
 */
@Component({
  selector: 'jc-frase-da-jornada',
  imports: [Icone],
  templateUrl: './frase-da-jornada.html',
  styleUrl: './frase-da-jornada.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class FraseDaJornada {
  readonly posicoes = input.required<PosicaoDaFrase[]>();
  readonly faseAtualId = input<string | null>(null);

  readonly espacos = computed(() => montarEspacos(this.posicoes(), this.faseAtualId()));
  readonly conquistadas = computed(() => contarConquistadas(this.posicoes()));
  readonly total = computed(() => this.posicoes().length);
}

import { ChangeDetectionStrategy, Component, computed, inject } from '@angular/core';

import { TemaService } from '../../nucleo/tema-service';
import { Icone } from '../icone/icone';

/**
 * Par de botoes sol/lua que troca o tema (design.md secao 2). RNF01.
 *
 * Sao dois <button> com aria-pressed, e nao um interruptor so: cada botao diz
 * qual modo ele liga, e o leitor de tela anuncia qual esta ativo.
 */
@Component({
  selector: 'jc-seletor-tema',
  imports: [Icone],
  templateUrl: './seletor-tema.html',
  styleUrl: './seletor-tema.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class SeletorTema {
  private readonly temaService = inject(TemaService);

  readonly claroAtivo = computed(() => this.temaService.tema() === 'claro');
  readonly escuroAtivo = computed(() => this.temaService.tema() === 'escuro');

  escolherClaro(): void {
    this.temaService.escolher('claro');
  }

  escolherEscuro(): void {
    this.temaService.escolher('escuro');
  }
}

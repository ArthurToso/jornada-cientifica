import { ChangeDetectionStrategy, Component, computed, input, signal } from '@angular/core';

import { Icone } from '../icone/icone';

/** Contador do modulo, para cada instancia ter o proprio id de aria-controls. */
let proximoId = 0;

/**
 * Dicas da etapa (RF22, RF23), recolhidas atras de "Dicas para esta produção"
 * (design.md secao 8). Usado pela tarefa de escrita e pela entrega de arquivos: antes
 * da JC0079 o bloco morava so na de escrita, e as dicas cadastradas da etapa de PDFs
 * nunca apareciam.
 *
 * O texto vem da configuracao da etapa em banco (RNF14) e nem toda etapa tem. Sem
 * dicas, o componente nao desenha nada — nem o gatilho.
 */
@Component({
  selector: 'jc-dicas-etapa',
  imports: [Icone],
  templateUrl: './dicas-etapa.html',
  styleUrl: './dicas-etapa.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class DicasEtapa {
  readonly dicas = input<string | null>(null);

  readonly abertas = signal(false);
  readonly idDoTexto = 'jc-dicas-texto-' + ++proximoId;

  /**
   * Testa tambem o texto em branco, e nao so o null: a coluna jrn_etapa.dicas aceita
   * string vazia, e um cadastro descuidado deixaria um gatilho que abre para nada.
   */
  readonly temDicas = computed(() => {
    const dicas: string | null = this.dicas();
    if (dicas === null) {
      return false;
    }
    return dicas.trim().length > 0;
  });

  /** Abre e fecha. Nao emite nada: quem usa o componente nem fica sabendo. */
  alternar(): void {
    this.abertas.set(!this.abertas());
  }
}

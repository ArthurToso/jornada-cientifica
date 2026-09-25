import { ChangeDetectionStrategy, Component, input, output } from '@angular/core';

export type VarianteBotao = 'primario' | 'secundario' | 'texto' | 'destrutivo' | 'destrutivo-texto';

/**
 * Botao do sistema. `carregando` desabilita o clique e troca o rotulo por um
 * spinner — e assim que toda tela mostra que uma chamada esta em andamento.
 */
@Component({
  selector: 'jc-botao',
  templateUrl: './botao.html',
  styleUrl: './botao.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class Botao {
  readonly variante = input<VarianteBotao>('primario');
  readonly tipo = input<'button' | 'submit'>('button');
  readonly desabilitado = input(false);
  readonly carregando = input(false);
  readonly larguraTotal = input(false);
  /** Botao de linha (Baixar num item de anexo): menor, para caber ao lado do nome. */
  readonly pequeno = input(false);

  readonly acionado = output<void>();

  aoClicar(): void {
    if (this.desabilitado() || this.carregando()) {
      return;
    }
    this.acionado.emit();
  }
}

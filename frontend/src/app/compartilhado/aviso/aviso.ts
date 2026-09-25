import { ChangeDetectionStrategy, Component, computed, input } from '@angular/core';

import { Icone, NomeIcone } from '../icone/icone';

export type TipoAviso = 'info' | 'sucesso' | 'alerta' | 'erro';

/**
 * Aviso do sistema (design.md secao 8): icone + texto numa caixa da cor do tipo.
 * O texto entra por projecao (<jc-aviso tipo="erro">Mensagem</jc-aviso>) e pode
 * trazer um botao junto, como no aviso de revisita.
 *
 * O `role` muda com o tipo. Erro e `alert`: o leitor de tela interrompe o que estiver
 * lendo e anuncia na hora. Os outros sao `status`: anunciados quando o leitor fica livre,
 * sem cortar a pessoa.
 */
@Component({
  selector: 'jc-aviso',
  imports: [Icone],
  templateUrl: './aviso.html',
  styleUrl: './aviso.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class Aviso {
  readonly tipo = input<TipoAviso>('info');
  /** Troca o icone padrao do tipo (ex.: relogio em "sua sessao expirou"). */
  readonly icone = input<NomeIcone | null>(null);

  readonly papel = computed<'alert' | 'status'>(() => {
    if (this.tipo() === 'erro') {
      return 'alert';
    }
    return 'status';
  });

  readonly iconeDesenhado = computed<NomeIcone>(() => {
    const escolhido = this.icone();
    if (escolhido !== null) {
      return escolhido;
    }
    return this.iconePadrao();
  });

  private iconePadrao(): NomeIcone {
    switch (this.tipo()) {
      case 'sucesso':
        return 'check';
      case 'alerta':
        return 'alerta';
      case 'erro':
        return 'alerta';
      default:
        return 'info';
    }
  }
}

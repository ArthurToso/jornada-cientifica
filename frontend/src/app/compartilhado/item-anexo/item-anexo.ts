import { ChangeDetectionStrategy, Component, computed, input } from '@angular/core';

import { Icone } from '../icone/icone';

/**
 * Tamanho de arquivo para gente ler: KB inteiro ate 1 MB, depois MB com uma casa e
 * virgula decimal ("2,4 MB"), como se escreve em portugues.
 * Mora aqui porque quase todo tamanho mostrado na tela e de um anexo; a tela de
 * orientacoes tambem usa para a lista de arquivos escolhidos antes do envio.
 */
export function tamanhoLegivel(bytes: number): string {
  const kilobytes = bytes / 1024;
  if (kilobytes < 1024) {
    return `${kilobytes.toFixed(0)} KB`;
  }
  const megabytes = (kilobytes / 1024).toFixed(1);
  return `${megabytes.replace('.', ',')} MB`;
}

/**
 * Uma linha de arquivo (design.md secao 8): icone num quadrado azul, nome, tamanho e
 * as acoes de quem usa (Baixar, Excluir, remover da lista), que entram por projecao.
 * O que vai embaixo da linha — barra de progresso, mensagem de erro do envio — entra
 * no slot `[detalhe]`.
 *
 *   <jc-item-anexo [nome]="anexo.nomeOriginal" [tamanhoBytes]="anexo.tamanhoBytes">
 *     <jc-botao variante="secundario" (acionado)="baixar(anexo)">Baixar</jc-botao>
 *   </jc-item-anexo>
 */
@Component({
  selector: 'jc-item-anexo',
  imports: [Icone],
  templateUrl: './item-anexo.html',
  styleUrl: './item-anexo.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ItemAnexo {
  readonly nome = input.required<string>();
  readonly tamanhoBytes = input.required<number>();
  /** Arquivo recusado no envio: a borda fica vermelha. */
  readonly erro = input(false);

  readonly tamanho = computed(() => tamanhoLegivel(this.tamanhoBytes()));
}

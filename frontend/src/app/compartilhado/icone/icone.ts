import { ChangeDetectionStrategy, Component, input } from '@angular/core';

/**
 * Nomes dos icones que existem. Tipo fechado de proposito: um nome digitado errado
 * quebra o ng build, em vez de desenhar um icone vazio sem ninguem perceber.
 * Icone novo = um nome aqui + um @case em icone.html.
 */
export type NomeIcone =
  | 'alerta'
  | 'anexo'
  | 'arquivo'
  | 'aspas'
  | 'avaliacoes'
  | 'baixar'
  | 'cadeado'
  | 'check'
  | 'controle'
  | 'conversa'
  | 'coroa'
  | 'chevron-baixo'
  | 'chevron-cima'
  | 'documento'
  | 'email'
  | 'engrenagem'
  | 'enviar'
  | 'estrela'
  | 'festa'
  | 'formatura'
  | 'fechar'
  | 'frasco'
  | 'info'
  | 'instituicao'
  | 'lampada'
  | 'livro'
  | 'lua'
  | 'mais'
  | 'medalha'
  | 'olho'
  | 'olho-fechado'
  | 'orientacoes'
  | 'painel'
  | 'pausar'
  | 'play'
  | 'relogio'
  | 'reproduzir'
  | 'revisitar'
  | 'sair'
  | 'sair-tela-cheia'
  | 'sem-som'
  | 'seta-direita'
  | 'sino'
  | 'sol'
  | 'som'
  | 'tela-cheia'
  | 'turma'
  | 'upload'
  | 'usuario'
  | 'voltar';

/**
 * Icone de traco (design.md secao 9): grade 24x24, traco de 2px, cantos arredondados,
 * no estilo Lucide. Os desenhos foram copiados do canvas de referencia.
 *
 * A cor vem de `currentColor`, ou seja, da cor do texto em volta — o icone segue o
 * tema sem codigo proprio. E sempre aria-hidden: quem da nome ao icone e o texto ao
 * lado ou o aria-label do botao que o contem.
 *
 * Cada desenho mora num @case do template, e nao numa string injetada com innerHTML:
 * o sanitizador do Angular remove <svg> e <path> de innerHTML, e contorna-lo exigiria
 * bypassSecurityTrustHtml.
 */
@Component({
  selector: 'jc-icone',
  templateUrl: './icone.html',
  styleUrl: './icone.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class Icone {
  readonly nome = input.required<NomeIcone>();
  readonly tamanho = input(20);
}

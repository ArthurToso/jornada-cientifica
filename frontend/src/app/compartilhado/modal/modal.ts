import {
  AfterViewInit,
  ChangeDetectionStrategy,
  Component,
  ElementRef,
  OnDestroy,
  input,
  output,
  viewChild,
} from '@angular/core';

// Contador do modulo: cada modal aberto ganha um id de titulo proprio, para o
// aria-labelledby nunca apontar para o titulo de outro modal.
let proximoNumero = 0;

/**
 * Modal de confirmacao (design.md secao 8). A tela decide quando ele existe, com um
 * @if em volta; o modal so desenha e avisa que quer fechar.
 *
 * Uso:
 *   <jc-modal titulo="Excluir este anexo?" destaque="guia.pdf" (fechar)="cancelar()">
 *     <p>Texto explicando o que acontece.</p>
 *     <p class="jc-modal__calma">Texto de apoio, mais suave.</p>
 *     <ng-container acoes>
 *       <jc-botao variante="secundario" (acionado)="cancelar()">Cancelar</jc-botao>
 *       <jc-botao variante="destrutivo" (acionado)="confirmar()">Excluir</jc-botao>
 *     </ng-container>
 *   </jc-modal>
 *
 * Variante especial (JC0113): `[especial]="true"` troca o card pelo roxo da subida de
 * nivel, centralizado e com titulo grande. O slot `topo` desenha algo acima do titulo
 * (a medalha do nivel), porque o titulo e o primeiro elemento da caixa:
 *   <jc-modal [titulo]="..." [especial]="true" (fechar)="...">
 *     <img topo src="medalha-nivel2.svg" alt="..." />
 *     ...
 *   </jc-modal>
 *
 * Teclado: Esc e o clique no veu emitem `fechar`. Ao abrir, o foco entra no modal;
 * ao fechar, volta para o elemento que estava focado antes (em geral, o botao que abriu).
 * Sem isso, quem usa teclado abriria o modal e continuaria navegando atras do veu.
 * O Tab ainda pode sair do modal: prender o foco la dentro fica registrado como
 * pendencia no design.md, secao 11.
 */
@Component({
  selector: 'jc-modal',
  templateUrl: './modal.html',
  styleUrl: './modal.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
  // Esc no documento inteiro, e nao so dentro da caixa: se a pessoa clicou fora e o
  // foco saiu da caixa, o Esc ainda precisa fechar. O Angular remove este ouvinte
  // sozinho quando o modal sai da tela.
  host: {
    '(document:keydown.escape)': 'pedirParaFechar()',
  },
})
export class Modal implements AfterViewInit, OnDestroy {
  readonly titulo = input.required<string>();
  /** Nome do que a acao afeta (arquivo, aluno), mostrado numa faixa abaixo do titulo. */
  readonly destaque = input<string | null>(null);
  /** Card roxo da celebracao (design.md secao 8), em vez do painel comum. */
  readonly especial = input(false);

  readonly fechar = output<void>();

  readonly idTitulo = `jc-modal-titulo-${proximoNumero++}`;

  private readonly caixa = viewChild.required<ElementRef<HTMLElement>>('caixa');
  private focoAnterior: HTMLElement | null = null;

  /*
   * ngAfterViewInit, e nao ngOnInit: so depois da primeira renderizacao a caixa existe
   * no DOM e pode receber o foco.
   */
  ngAfterViewInit(): void {
    const ativo = document.activeElement;
    if (ativo instanceof HTMLElement) {
      this.focoAnterior = ativo;
    }
    this.caixa().nativeElement.focus();
  }

  ngOnDestroy(): void {
    // O elemento pode ter saido da tela junto com o modal (ex.: a linha do aluno
    // desmatriculado); isConnected evita focar algo que nao existe mais.
    if (this.focoAnterior !== null && this.focoAnterior.isConnected) {
      this.focoAnterior.focus();
    }
  }

  pedirParaFechar(): void {
    this.fechar.emit();
  }
}

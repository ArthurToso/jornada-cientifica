import { ChangeDetectionStrategy, Component, input } from '@angular/core';
import { QuillViewComponent } from 'ngx-quill';

/**
 * Desenha um Delta em modo leitura, sem toolbar e sem campo editavel.
 *
 * <p>Existe porque guardar Delta tem um custo do lado da leitura: o conteudo nao e
 * uma string que se possa interpolar no template — precisa do Quill para virar texto
 * formatado na tela. Esse e o preco pago para a conversao LaTeX da Fase 5 ficar
 * simples, e ele se paga uma vez, aqui.
 *
 * <p><b>Por que isto e mais seguro do que renderizar HTML.</b> O Quill so desenha os
 * formatos que ele conhece; um Delta com algo estranho vira texto, nao markup. E
 * como o servidor ja recusou tudo que esta fora da toolbar (ConteudoRico.validar),
 * nada aqui chega a ser HTML que o aluno escreveu.
 */
@Component({
  selector: 'jc-visualizador-rico',
  imports: [QuillViewComponent],
  template: `<quill-view format="json" [content]="conteudo()" />`,
  styleUrl: './visualizador-rico.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class VisualizadorRico {
  /** O Delta, como string JSON, tal como veio do servidor. */
  readonly conteudo = input.required<string | null>();
}

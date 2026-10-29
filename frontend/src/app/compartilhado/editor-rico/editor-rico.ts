import { ChangeDetectionStrategy, Component, computed, input, model } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { QuillEditorComponent } from 'ngx-quill';
import Quill from 'quill';
import { BlockEmbed } from 'quill/blots/block';
import Inline from 'quill/blots/inline';

import { contarPalavras } from '../contar-palavras';

import {
  FORMATOS_ACADEMICOS,
  FORMATOS_DA_POSTAGEM,
  FORMATOS_DO_TITULO,
  MODULOS_DA_POSTAGEM,
  MODULOS_DO_EDITOR,
  MODULOS_DO_TITULO,
} from './toolbar-academica';

/**
 * `academico` e o editor das secoes do artigo; `titulo` e a barra reduzida, de uma
 * linha so, da etapa de titulo (Fase 1); `postagem` e o texto da Comunidade (RF62).
 */
export type ModoDoEditor = 'academico' | 'titulo' | 'postagem';

/** O que o ngx-quill entrega no evento de mudanca de conteudo. */
interface MudancaDoQuill {
  editor: { getText(): string };
  content: unknown;
}

interface InstanciaQuill {
  getText(): string;
  getLength(): number;
  getSelection(focus?: boolean): { index: number } | null;
  insertText(indice: number, texto: string, formatos: Record<string, string>, origem?: string): void;
  setSelection(indice: number, tamanho: number, origem?: string): void;
  format(nome: string, valor: boolean, origem?: string): void;
  insertEmbed(indice: number, tipo: string, valor: unknown, origem?: string): void;
}

class CitacaoBlot extends Inline {
  static override blotName = 'citacao';
  static override tagName = 'span';
  static override className = 'jc-citacao-editor';

  static override create(valor: string): HTMLElement {
    const elemento = super.create() as HTMLElement;
    elemento.dataset['referenciaId'] = valor;
    elemento.contentEditable = 'false';
    return elemento;
  }

  static override formats(elemento: HTMLElement): string {
    return elemento.dataset['referenciaId'] ?? '';
  }
}

class FiguraBlot extends BlockEmbed {
  static override blotName = 'figura';
  static override tagName = 'figure';

  static override create(valor: { figuraId: string }): HTMLElement {
    const elemento = super.create() as HTMLElement;
    elemento.dataset['figuraId'] = valor.figuraId;
    elemento.textContent = `Figura ${valor.figuraId} — a legenda será exibida no preview`;
    return elemento;
  }

  static override value(elemento: HTMLElement): { figuraId: string } {
    return { figuraId: elemento.dataset['figuraId'] ?? '' };
  }
}

Quill.register(FiguraBlot);
Quill.register(CitacaoBlot);

/**
 * Editor de texto formatado para as etapas de escrita longa. RF21.
 *
 * <p><b>O valor e um Delta, nao HTML.</b> `valor` carrega o mesmo JSON que o servidor
 * guarda — a mesma string dos dois lados, sem conversao no meio. Foi escolhido assim
 * porque na Fase 5 esse conteudo vira LaTeX, e um Delta se converte com uma varredura
 * linear; HTML exigiria parser, recursao sobre arvore e sanitizacao em todo render.
 *
 * <p><b>Por que o contador nao usa o comprimento do valor.</b> `valor().length`
 * contaria chaves, aspas e nomes de atributo do JSON. O que vale para os limites da
 * etapa e o texto que o aluno escreveu, e e ele que `quantidadeDeCaracteres` emite —
 * o mesmo criterio que o backend aplica com ConteudoRico.extrairTextoSimples. Se os
 * dois discordassem, a tela liberaria o botao e o servidor recusaria o envio.
 *
 * <p><b>Por que carregar e emitir sao entradas separadas.</b> `conteudoInicial` so e
 * lido pelo Quill quando a tela carrega a versao anterior; `valor` so sai daqui. O
 * `[ngModel]` do template e de MAO UNICA de proposito: com `[(ngModel)]` o componente
 * reescreveria o conteudo do editor a cada tecla, e o cursor pularia para o comeco do
 * texto. O quill-editor nao aceita um input `content` — ele e um ControlValueAccessor,
 * entao carregar conteudo nele passa obrigatoriamente por ngModel ou formControl.
 */
@Component({
  selector: 'jc-editor-rico',
  imports: [QuillEditorComponent, FormsModule],
  templateUrl: './editor-rico.html',
  styleUrl: './editor-rico.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
  host: { '[class.jc-editor--titulo]': "modo() === 'titulo'" },
})
export class EditorRico {
  private editor: InstanciaQuill | null = null;
  /** Delta ja gravado, para o aluno continuar de onde parou. Nulo numa etapa nova. */
  readonly conteudoInicial = input<string | null>(null);

  /** O Delta atual, como string JSON. Sai daqui para a tela que vai submeter. */
  readonly valor = model<string>('');

  /** Caracteres do TEXTO escrito, nunca do JSON. Atualizado a cada digitacao. */
  readonly quantidadeDeCaracteres = model(0);

  /** Palavras do TEXTO escrito (contarPalavras), para o limite da postagem. RF63 */
  readonly quantidadeDePalavras = model(0);

  /**
   * Limite em palavras, em vez de caracteres. Hoje so a postagem da Comunidade usa (RF63:
   * 5.000 palavras). Com ele preenchido, o contador mostra palavras.
   */
  readonly maximoDePalavras = input<number | null>(null);

  readonly rotulo = input<string | null>(null);
  readonly placeholder = input('');
  readonly desabilitado = input(false);
  readonly minimo = input<number | null>(null);
  readonly maximo = input<number | null>(null);

  /**
   * Lido uma vez so: o Quill monta toolbar, formatos e atalhos quando o editor e
   * criado e nao os reconfigura depois. Trocar o modo com o editor ja na tela nao
   * teria efeito — por isso a tela decide o modo antes de desenhar o editor.
   */
  readonly modo = input<ModoDoEditor>('academico');

  readonly modulos = computed(() => {
    if (this.modo() === 'titulo') {
      return MODULOS_DO_TITULO;
    }
    if (this.modo() === 'postagem') {
      return MODULOS_DA_POSTAGEM;
    }
    return MODULOS_DO_EDITOR;
  });

  readonly formatos = computed(() => {
    if (this.modo() === 'titulo') {
      return FORMATOS_DO_TITULO;
    }
    if (this.modo() === 'postagem') {
      return FORMATOS_DA_POSTAGEM;
    }
    return FORMATOS_ACADEMICOS;
  });

  readonly abaixoDoMinimo = computed(() => {
    const minimo = this.minimo();
    return minimo !== null && this.quantidadeDeCaracteres() < minimo;
  });

  readonly acimaDoMaximo = computed(() => {
    const maximo = this.maximo();
    const passouDosCaracteres = maximo !== null && this.quantidadeDeCaracteres() > maximo;
    const maximoDePalavras = this.maximoDePalavras();
    const passouDasPalavras = maximoDePalavras !== null && this.quantidadeDePalavras() > maximoDePalavras;
    return passouDosCaracteres || passouDasPalavras;
  });

  /** "5.000", com ponto de milhar, para o contador. */
  readonly maximoDePalavrasLegivel = computed(() => {
    const maximo = this.maximoDePalavras();
    if (maximo === null) {
      return '';
    }
    return maximo.toLocaleString('pt-BR');
  });

  readonly foraDoLimite = computed(() => this.abaixoDoMinimo() || this.acimaDoMaximo());

  aoMudarConteudo(mudanca: MudancaDoQuill): void {
    this.atualizarContagem(mudanca.editor.getText());
    this.valor.set(JSON.stringify(mudanca.content));
  }

  /**
   * Conta tambem o texto que ja chegou carregado (versao anterior, secao da edicao
   * final). RF21, RF86.
   *
   * <p>Quando a tela desenha o editor com `conteudoInicial` ja preenchido, o ngx-quill
   * poe esse conteudo com a origem 'silent'. Com 'silent' o Quill nao dispara
   * text-change, entao `aoMudarConteudo` nao roda e o contador ficaria em 0 ate o aluno
   * digitar (JC0125). O ngx-quill so emite onEditorCreated depois de por o conteudo,
   * por isso aqui `getText()` ja devolve o texto carregado.
   *
   * <p>`valor` fica de fora de proposito: a tela ja guarda o conteudo carregado no
   * proprio sinal, e reemitir aqui so trocaria a string pelo mesmo Delta.
   */
  aoCriarEditor(editor: InstanciaQuill): void {
    this.editor = editor;
    this.atualizarContagem(editor.getText());
  }

  private atualizarContagem(texto: string): void {
    // getText() sempre termina com o "\n" que o Quill mantem internamente e que o
    // aluno nao digitou; sem o trim, um campo vazio contaria 1 caractere.
    this.quantidadeDeCaracteres.set(texto.trim().length);
    this.quantidadeDePalavras.set(contarPalavras(texto));
  }

  inserirFigura(figuraId: string): void {
    if (this.editor === null) {
      return;
    }
    this.editor.insertEmbed(this.editor.getLength() - 1, 'figura', { figuraId }, 'user');
    this.editor.insertEmbed(this.editor.getLength() - 1, 'text', '\n', 'user');
  }

  inserirCitacao(referenciaId: string): void {
    if (this.editor === null) return;
    const posicao = this.editor.getSelection(true)?.index ?? this.editor.getLength() - 1;
    this.editor.insertText(posicao, '[ref]', { citacao: referenciaId }, 'user');
    this.editor.setSelection(posicao + 5, 0, 'user');
    this.editor.format('citacao', false, 'user');
  }
}

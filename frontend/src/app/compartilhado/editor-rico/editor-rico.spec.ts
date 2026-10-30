import { TestBed } from '@angular/core/testing';
import Quill from 'quill';
import { EditorRico } from './editor-rico';
import { FORMATOS_DO_TITULO, MODULOS_DO_TITULO } from './toolbar-academica';

/**
 * O ngx-quill carrega o Quill de forma assincrona e so emite onEditorCreated num
 * requestAnimationFrame seguinte. Espera, quadro a quadro, ate o editor existir.
 */
async function esperarEditorCriado(editor: EditorRico): Promise<void> {
  const espiao = spyOn(editor, 'aoCriarEditor').and.callThrough();
  for (let quadro = 0; quadro < 100 && espiao.calls.count() === 0; quadro++) {
    await new Promise((pronto) => requestAnimationFrame(pronto));
  }
  if (espiao.calls.count() === 0) {
    fail('o ngx-quill nao criou o editor');
  }
}

describe('EditorRico', () => {
  it('insere a mesma fonte em posições distintas como identificador preservado no Delta', async () => {
    await TestBed.configureTestingModule({ imports: [EditorRico] }).compileComponents();
    const fixture = TestBed.createComponent(EditorRico);
    const host = document.createElement('div');
    document.body.append(host);
    try {
      const quill = new Quill(host);
      fixture.componentInstance.aoCriarEditor(quill);
      quill.setText('Dois pontos no texto');
      const id = '00000000-0000-0000-0000-000000000001';
      quill.setSelection(5, 0);
      fixture.componentInstance.inserirCitacao(id);
      quill.setSelection(quill.getLength() - 1, 0);
      fixture.componentInstance.inserirCitacao(id);
      const marcadores = quill.getContents().ops.filter((op) => op.attributes?.['citacao'] === id);

      expect(marcadores).toHaveSize(2);
      expect(marcadores.every((op) => op.insert === '[ref]')).toBeTrue();
      expect([...host.querySelectorAll<HTMLElement>('.jc-citacao-editor')]
        .every((elemento) => elemento.contentEditable === 'false')).toBeTrue();
    } finally {
      host.remove();
    }
  });

  // JC0125: o texto carregado chega ao Quill com origem 'silent', sem text-change.
  // Estes testes desenham o editor de verdade (ngx-quill + Quill) para pegar isso.
  describe('contador com texto carregado', () => {
    async function desenharCom(conteudoInicial: string | null) {
      await TestBed.configureTestingModule({ imports: [EditorRico] }).compileComponents();
      const fixture = TestBed.createComponent(EditorRico);
      fixture.componentRef.setInput('conteudoInicial', conteudoInicial);
      fixture.detectChanges();
      await esperarEditorCriado(fixture.componentInstance);
      return fixture;
    }

    it('mostra caracteres e palavras do texto carregado sem o aluno digitar', async () => {
      const editor = (await desenharCom('{"ops":[{"insert":"Texto ja enviado antes\\n"}]}')).componentInstance;

      expect(editor.quantidadeDeCaracteres()).toBe('Texto ja enviado antes'.length);
      expect(editor.quantidadeDePalavras()).toBe(4);
    });

    it('editor vazio continua em zero', async () => {
      const editor = (await desenharCom(null)).componentInstance;

      expect(editor.quantidadeDeCaracteres()).toBe(0);
      expect(editor.quantidadeDePalavras()).toBe(0);
    });

    it('depois de carregado, digitar continua atualizando o contador', async () => {
      const fixture = await desenharCom('{"ops":[{"insert":"Texto carregado\\n"}]}');
      const container = fixture.nativeElement.querySelector('.ql-container') as HTMLElement;
      const quill = Quill.find(container) as Quill;

      quill.insertText(0, 'Mais ', 'user');

      expect(fixture.componentInstance.quantidadeDeCaracteres()).toBe('Mais Texto carregado'.length);
      expect(fixture.componentInstance.quantidadeDePalavras()).toBe(3);
    });
  });

  describe('modo titulo', () => {
    let conjunto: HTMLElement;
    let quill: Quill;

    // Um Quill montado com a mesma configuracao que o jc-editor-rico passa ao
    // ngx-quill no modo titulo. O Quill insere a barra como irma ANTERIOR do
    // elemento do editor — o conjunto existe para segurar os dois e sair junto.
    beforeEach(() => {
      conjunto = document.createElement('div');
      const host = document.createElement('div');
      conjunto.append(host);
      document.body.append(conjunto);
      quill = new Quill(host, { modules: MODULOS_DO_TITULO, formats: FORMATOS_DO_TITULO });
    });

    afterEach(() => {
      conjunto.remove();
    });

    it('oferece so negrito, italico e sub/sobrescrito na barra', () => {
      const barra = conjunto.querySelector('.ql-toolbar') as HTMLElement;

      expect(barra.querySelector('.ql-bold')).not.toBeNull();
      expect(barra.querySelector('.ql-italic')).not.toBeNull();
      expect(barra.querySelectorAll('.ql-script').length).toBe(2);
      expect(barra.querySelector('.ql-list')).toBeNull();
      expect(barra.querySelector('.ql-blockquote')).toBeNull();
      expect(barra.querySelector('.ql-link')).toBeNull();
    });

    it('descarta lista colada mas mantem o italico', () => {
      quill.setContents([
        { insert: 'Zea mays', attributes: { italic: true } },
        { insert: '\n', attributes: { list: 'bullet' } },
      ]);

      expect(quill.getContents().ops).toEqual([
        { insert: 'Zea mays', attributes: { italic: true } },
        { insert: '\n' },
      ]);
    });

    it('o atalho que engole o Enter roda antes do Enter generico do Quill', () => {
      const teclado = quill.getModule('keyboard') as {
        bindings: Record<string, Array<{ handler: unknown }>>;
        handleEnter: unknown;
      };
      const nosso = MODULOS_DO_TITULO.keyboard.bindings.tituloSemQuebraDeLinha.handler;
      const doEnter = teclado.bindings['Enter'];

      const posicaoDoNosso = doEnter.findIndex((atalho) => atalho.handler === nosso);
      const posicaoDoGenerico = doEnter.findIndex((atalho) => atalho.handler === teclado.handleEnter);

      expect(posicaoDoNosso).toBeGreaterThanOrEqual(0);
      expect(posicaoDoNosso).toBeLessThan(posicaoDoGenerico);
      expect(nosso()).toBeFalse();
    });
  });
});

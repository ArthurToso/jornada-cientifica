import { TestBed } from '@angular/core/testing';
import Quill from 'quill';
import { EditorRico } from './editor-rico';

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
});

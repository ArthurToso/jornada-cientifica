import { contarPalavras } from './contar-palavras';

/** Os mesmos casos de ConteudoDaPostagemTest no backend: as duas contas precisam bater. */
describe('contarPalavras', () => {
  it('texto vazio ou só de espaços tem zero palavras', () => {
    expect(contarPalavras('')).toBe(0);
    expect(contarPalavras('   \n ')).toBe(0);
    expect(contarPalavras('  ')).toBe(0);
  });

  it('separa por espaço, tab e quebra de linha', () => {
    expect(contarPalavras('uma')).toBe(1);
    expect(contarPalavras('  duas   palavras \n')).toBe(2);
    expect(contarPalavras('linha um\nlinha\tdois')).toBe(4);
    expect(contarPalavras('artigo-cientifico')).toBe(1);
  });

  it('espaço não separável também separa', () => {
    expect(contarPalavras('duas palavras')).toBe(2);
    expect(contarPalavras(' uma')).toBe(1);
  });
});

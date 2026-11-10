import { TestBed } from '@angular/core/testing';

import { PosicaoDaFrase } from '../../../nucleo/modelos';
import { FraseDaJornada } from './frase-da-jornada';

function posicao(ordem: number, conquistada: boolean, texto: string | null): PosicaoDaFrase {
  return { faseId: `fase-${ordem}`, faseOrdem: ordem, conquistada, texto };
}

function desenhar(posicoes: PosicaoDaFrase[], faseAtualId: string | null): HTMLElement {
  const fixture = TestBed.createComponent(FraseDaJornada);
  fixture.componentRef.setInput('posicoes', posicoes);
  fixture.componentRef.setInput('faseAtualId', faseAtualId);
  fixture.detectChanges();
  return fixture.nativeElement as HTMLElement;
}

function textos(elemento: HTMLElement, seletor: string): string[] {
  const encontrados: string[] = [];
  elemento.querySelectorAll(seletor).forEach((no) => encontrados.push((no.textContent ?? '').trim()));
  return encontrados;
}

describe('FraseDaJornada', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({ imports: [FraseDaJornada] }).compileComponents();
  });

  it('com nenhuma palavra ganha, mostra 0 de 5 e nenhum trecho', () => {
    const tela = desenhar(
      [1, 2, 3, 4, 5].map((ordem) => posicao(ordem, false, null)),
      'fase-1',
    );

    expect(tela.querySelector('.jc-frase__contagem')?.textContent).toContain('0 de 5 palavras');
    expect(tela.querySelectorAll('.jc-espaco--ganho').length).toBe(0);
    expect(tela.querySelectorAll('.jc-espaco--atual').length).toBe(1);
    expect(tela.querySelectorAll('.jc-espaco--especial').length).toBe(1);
  });

  it('com uma palavra ganha, mostra o trecho e o "? ? ?" da fase atual', () => {
    const tela = desenhar(
      [posicao(1, true, 'Grandes'), posicao(2, false, null), posicao(3, false, null), posicao(4, false, null), posicao(5, false, null)],
      'fase-2',
    );

    expect(tela.querySelector('.jc-frase__contagem')?.textContent).toContain('1 de 5 palavras');
    expect(textos(tela, '.jc-espaco--ganho .jc-espaco__caixa')).toEqual(['Grandes']);
    expect(tela.querySelector('.jc-espaco--atual .jc-espaco__caixa')?.textContent).toContain('? ? ?');
  });

  it('com as cinco ganhas, mostra a frase inteira na faixa', () => {
    const palavras = ['Grandes', 'ideias', 'merecem', 'ser', 'escritas.'];
    const tela = desenhar(
      palavras.map((palavra, i) => posicao(i + 1, true, palavra)),
      null,
    );

    expect(tela.querySelector('.jc-frase__contagem')?.textContent).toContain('5 de 5 palavras');
    expect(textos(tela, '.jc-espaco--ganho .jc-espaco__caixa')).toEqual(palavras);
  });

  it('fase concluida sem trecho aparece como "sem palavra"', () => {
    const tela = desenhar([posicao(1, true, null), posicao(2, false, null)], 'fase-2');

    expect(tela.querySelector('.jc-espaco--sem-palavra')?.textContent).toContain('sem palavra');
    expect(tela.querySelector('.jc-espaco--sem-palavra .jc-espaco__legenda')?.textContent).toContain('Fase 1 · concluída');
  });

  it('o espaco bloqueado diz o estado por escrito, nao so pelo cadeado', () => {
    const tela = desenhar([posicao(1, false, null), posicao(2, false, null), posicao(3, false, null)], 'fase-1');

    expect(tela.querySelector('.jc-espaco--bloqueado')?.textContent).toContain('bloqueada');
  });
});

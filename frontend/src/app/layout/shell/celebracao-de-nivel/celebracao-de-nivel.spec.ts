import { TestBed } from '@angular/core/testing';

import { ProgressoDeNivel } from '../../../nucleo/modelos';
import { CelebracaoDeNivel } from './celebracao-de-nivel';

describe('CelebracaoDeNivel', () => {
  const aprendiz: ProgressoDeNivel = {
    numero: 2,
    nome: 'Aprendiz',
    xpMinimoDoNivelAtual: 70,
    xpMinimoDoProximoNivel: 200,
    nomeDoProximoNivel: 'Pesquisador',
    xpFaltandoParaOProximo: 120,
    percentualParaOProximo: 8,
  };

  const cientista: ProgressoDeNivel = {
    numero: 5,
    nome: 'Cientista',
    xpMinimoDoNivelAtual: 600,
    xpMinimoDoProximoNivel: null,
    nomeDoProximoNivel: null,
    xpFaltandoParaOProximo: 0,
    percentualParaOProximo: 100,
  };

  function montar(nivel: ProgressoDeNivel, xpTotal: number) {
    const fixture = TestBed.createComponent(CelebracaoDeNivel);
    fixture.componentRef.setInput('nivel', nivel);
    fixture.componentRef.setInput('xpTotal', xpTotal);
    fixture.detectChanges();
    return fixture;
  }

  it('usa o nome, o numero e o proximo nivel que vieram do servidor', () => {
    const tela: HTMLElement = montar(aprendiz, 80).nativeElement;

    expect(tela.querySelector('h2')?.textContent).toContain('Você chegou ao nível Aprendiz!');
    expect(tela.textContent).toContain('Nível 2 alcançado com 80 XP.');
    expect(tela.textContent).toContain('Próximo nível: Pesquisador, a partir de 200 XP.');
  });

  it('mostra a medalha do nivel pela convencao do numero', () => {
    const medalha: HTMLImageElement = montar(aprendiz, 80).nativeElement.querySelector('img');

    expect(medalha.getAttribute('src')).toBe('medalha-nivel2.svg');
    expect(medalha.alt).toBe('Medalha do nível Aprendiz');
  });

  it('no ultimo nivel nao fala em proximo nivel', () => {
    const tela: HTMLElement = montar(cientista, 610).nativeElement;

    expect(tela.textContent).toContain('Você chegou ao último nível da jornada.');
    expect(tela.textContent).not.toContain('Próximo nível');
  });

  it('avisa fechar e ver conquistas pelos botoes', () => {
    const fixture = montar(aprendiz, 80);
    let fechou = 0;
    let pediuConquistas = 0;
    fixture.componentInstance.fechar.subscribe(() => fechou++);
    fixture.componentInstance.verConquistas.subscribe(() => pediuConquistas++);

    const botoes: HTMLButtonElement[] = Array.from(fixture.nativeElement.querySelectorAll('jc-botao button'));
    botoes[0].click();
    botoes[1].click();

    expect(botoes[0].textContent).toContain('Fechar');
    expect(botoes[1].textContent).toContain('Ver conquistas');
    expect(fechou).toBe(1);
    expect(pediuConquistas).toBe(1);
  });
});

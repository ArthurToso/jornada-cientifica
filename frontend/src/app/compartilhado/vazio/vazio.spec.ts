import { TestBed } from '@angular/core/testing';

import { Vazio } from './vazio';

describe('Vazio', () => {
  it('mostra o titulo e so pinta de verde quando o vazio e boa noticia', () => {
    const fixture = TestBed.createComponent(Vazio);
    fixture.componentRef.setInput('titulo', 'Nenhuma produção aguardando avaliação.');
    fixture.detectChanges();

    const tela: HTMLElement = fixture.nativeElement;
    const circulo = tela.querySelector('.jc-vazio__icone') as HTMLElement;
    expect(tela.textContent).toContain('Nenhuma produção aguardando avaliação.');
    expect(circulo.classList).not.toContain('jc-vazio__icone--positivo');

    fixture.componentRef.setInput('positivo', true);
    fixture.detectChanges();
    expect(circulo.classList).toContain('jc-vazio__icone--positivo');
  });
});

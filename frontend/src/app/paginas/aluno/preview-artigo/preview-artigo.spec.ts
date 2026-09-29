import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';

import { ArtigoPreview } from '../../../nucleo/modelos';
import { PreviewArtigo } from './preview-artigo';

describe('PreviewArtigo', () => {
  it('pagina o texto pela altura A4 sem perder conteúdo nem criar coluna extra', async () => {
    await TestBed.configureTestingModule({
      imports: [PreviewArtigo],
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    }).compileComponents();

    const frase = 'A pesquisa acompanha a aprendizagem em ambientes virtuais de ensino superior. ';
    const conteudo = frase.repeat(180);
    const preview: ArtigoPreview = {
      jornadaId: 'jornada', faseLimite: 5, autor: 'Aluno', email: 'aluno@ufpr.br',
      curso: 'Tecnologia', universidade: 'UFPR',
      secoes: [
        { chave: 'titulo', titulo: 'Título', etapaId: 'titulo', formato: 'TEXTO_CURTO', conteudo: 'Artigo de teste', figuras: [] },
        { chave: 'introducao', titulo: 'Introdução', etapaId: 'introducao', formato: 'TEXTO_RICO', conteudo: JSON.stringify({ ops: [{ insert: conteudo }] }), figuras: [] },
      ],
    };
    const fixture = TestBed.createComponent(PreviewArtigo);
    fixture.detectChanges();
    TestBed.inject(HttpTestingController).expectOne('http://localhost:8080/api/artigo/preview?fase=5').flush(preview);
    fixture.detectChanges();

    const folhas = [...fixture.nativeElement.querySelectorAll('.jc-artigo-folha')] as HTMLElement[];
    const areas = [...fixture.nativeElement.querySelectorAll('.jc-artigo-pagina')] as HTMLElement[];
    const textoRenderizado = [...fixture.nativeElement.querySelectorAll('.jc-artigo-texto')]
      .map((elemento: HTMLElement) => elemento.textContent).join('');

    expect(folhas.length).toBeGreaterThan(1);
    expect(folhas.every((folha) => folha.offsetWidth === 794 && folha.offsetHeight === 1123)).toBeTrue();
    expect(areas.every((area) => area.scrollWidth <= area.clientWidth + 1 && area.scrollHeight <= area.clientHeight + 1)).toBeTrue();
    expect(textoRenderizado).toBe(conteudo);

    fixture.componentInstance.zoom.set(120);
    fixture.detectChanges();
    const contorno = fixture.nativeElement.querySelector('.jc-artigo-folha-zoom') as HTMLElement;
    expect(folhas[0].getBoundingClientRect().left).toBeCloseTo(contorno.getBoundingClientRect().left, 0);
    expect(folhas[0].getBoundingClientRect().width).toBeCloseTo(contorno.getBoundingClientRect().width, 0);
    expect(getComputedStyle(folhas[0]).fontSize).toBe('12px');
  });
});

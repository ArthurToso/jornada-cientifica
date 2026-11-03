import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { ActivatedRoute, convertToParamMap, provideRouter } from '@angular/router';
import { of, throwError } from 'rxjs';
import { HttpErrorResponse } from '@angular/common/http';

import { ArtigoService } from '../../../nucleo/artigo-service';
import { ArtigoPreview } from '../../../nucleo/modelos';
import { PreviewArtigo } from './preview-artigo';

describe('PreviewArtigo', () => {
  it('repete o número da mesma fonte e lista cada referência uma vez', async () => {
    await TestBed.configureTestingModule({
      imports: [PreviewArtigo],
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    }).compileComponents();
    const id = '00000000-0000-0000-0000-000000000001';
    const fixture = TestBed.createComponent(PreviewArtigo);
    fixture.detectChanges();
    const preview: ArtigoPreview = {
      jornadaId: 'jornada', faseLimite: 5, autor: 'Aluno', email: '', curso: null, universidade: null,
      referencias: [{ id, titulo: 'Fonte A', autores: 'Autora', ano: 2026, veiculo: null,
        doi: null, url: null, arquivoId: null, criadoEm: '', tipo: 'ARTIGO' }],
      secoes: [
        { chave: 'titulo', titulo: 'Título', etapaId: 'titulo', formato: 'TEXTO_CURTO', conteudo: 'Artigo', figuras: [] },
        { chave: 'introducao', titulo: 'Introdução', etapaId: 'introducao', formato: 'TEXTO_RICO',
          conteudo: JSON.stringify({ ops: [
            { insert: 'Uma afirmação ' }, { insert: '[ref]', attributes: { citacao: id } },
            { insert: ' e outra ' }, { insert: '[ref]', attributes: { citacao: id } },
            { insert: '\n' },
          ] }), figuras: [] },
      ],
    };
    TestBed.inject(HttpTestingController).expectOne('http://localhost:8080/api/artigo/preview?fase=5').flush(preview);
    fixture.detectChanges();

    const texto = fixture.nativeElement.textContent as string;
    expect(texto).toContain('Uma afirmação [1] e outra [1]');
    expect(texto.match(/\[1\] Autora/g)?.length).toBe(1);
  });

  it('desenha o titulo em Delta com italico e subscrito, numa linha so', async () => {
    await TestBed.configureTestingModule({
      imports: [PreviewArtigo],
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    }).compileComponents();
    const fixture = TestBed.createComponent(PreviewArtigo);
    fixture.detectChanges();
    const preview: ArtigoPreview = {
      jornadaId: 'jornada', faseLimite: 5, autor: 'Aluno', email: '', curso: null, universidade: null,
      referencias: [],
      secoes: [
        { chave: 'titulo', titulo: 'Título', etapaId: 'titulo', formato: 'TEXTO_RICO',
          conteudo: JSON.stringify({ ops: [
            { insert: 'Emissão de CO' }, { insert: '2', attributes: { script: 'sub' } },
            { insert: ' em ' }, { insert: 'Zea mays', attributes: { italic: true } },
            { insert: '\n' },
          ] }), figuras: [] },
      ],
    };
    TestBed.inject(HttpTestingController).expectOne('http://localhost:8080/api/artigo/preview?fase=5').flush(preview);
    fixture.detectChanges();

    const titulo = fixture.nativeElement.querySelector('.jc-artigo-cabecalho h1') as HTMLElement;
    expect(titulo.innerHTML).toBe('Emissão de CO<sub>2</sub> em <em>Zea mays</em>');
    expect(titulo.textContent).not.toContain('ops');
  });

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
      referencias: [],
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

// JC0126: o botao de exportar so existe no preview do artigo inteiro.
describe('PreviewArtigo, exportacao para o Overleaf', () => {
  function previewAte(fase: number): ArtigoPreview {
    return {
      jornadaId: 'jornada', faseLimite: fase, autor: 'Aluno', email: '', curso: null, universidade: null,
      referencias: [],
      secoes: [{ chave: 'titulo', titulo: 'Título', etapaId: 'titulo', formato: 'TEXTO_CURTO', conteudo: 'Artigo', figuras: [] }],
    };
  }

  async function desenharAte(fase: number) {
    await TestBed.configureTestingModule({
      imports: [PreviewArtigo],
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        provideRouter([]),
        { provide: ActivatedRoute, useValue: { queryParamMap: of(convertToParamMap({ fase: String(fase) })) } },
      ],
    }).compileComponents();
    const fixture = TestBed.createComponent(PreviewArtigo);
    fixture.detectChanges();
    TestBed.inject(HttpTestingController)
      .expectOne(`http://localhost:8080/api/artigo/preview?fase=${fase}`)
      .flush(previewAte(fase));
    fixture.detectChanges();
    return fixture;
  }

  function botaoDeExportar(elemento: HTMLElement): HTMLButtonElement | undefined {
    return [...elemento.querySelectorAll('button')].find((botao) => botao.textContent?.includes('Overleaf'));
  }

  it('aparece no preview da Fase 5 e chama a exportacao', async () => {
    const fixture = await desenharAte(5);
    const exportar = spyOn(TestBed.inject(ArtigoService), 'exportarParaOverleaf').and.returnValue(of(undefined));

    botaoDeExportar(fixture.nativeElement)!.click();

    expect(exportar).toHaveBeenCalledTimes(1);
    expect(fixture.componentInstance.exportando()).toBeFalse();
  });

  it('nao aparece no preview de uma fase anterior', async () => {
    const fixture = await desenharAte(4);

    expect(botaoDeExportar(fixture.nativeElement)).toBeUndefined();
  });

  it('em erro, mostra o detail do ProblemDetail que veio como Blob', async () => {
    const fixture = await desenharAte(5);
    const corpo = new Blob([JSON.stringify({ status: 409, detail: 'Envie a Conclusão antes de exportar.' })]);
    spyOn(TestBed.inject(ArtigoService), 'exportarParaOverleaf')
      .and.returnValue(throwError(() => new HttpErrorResponse({ status: 409, error: corpo })));

    fixture.componentInstance.exportar();
    // O texto do Blob e lido de forma assincrona.
    for (let tentativa = 0; tentativa < 20 && fixture.componentInstance.erroDaExportacao() === null; tentativa++) {
      await new Promise((pronto) => setTimeout(pronto, 10));
    }
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('Envie a Conclusão antes de exportar.');
    expect(fixture.componentInstance.exportando()).toBeFalse();
  });
});

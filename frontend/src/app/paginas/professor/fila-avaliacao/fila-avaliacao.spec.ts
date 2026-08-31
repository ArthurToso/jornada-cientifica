import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideRouter } from '@angular/router';

import { FilaAvaliacao } from './fila-avaliacao';
import { AvaliacaoRealizada, Decisao, PendenteDeAvaliacao } from '../../../nucleo/modelos';

describe('FilaAvaliacao', () => {
  let fila: FilaAvaliacao;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [FilaAvaliacao],
      providers: [provideHttpClient(), provideRouter([])],
    }).compileComponents();

    // Sem detectChanges de proposito: ngOnInit so roda na primeira deteccao de
    // mudanca, e aqui queremos o componente sem nenhuma chamada HTTP disparada.
    fila = TestBed.createComponent(FilaAvaliacao).componentInstance;
  });

  it('mostra a espera em minutos na primeira hora', () => {
    expect(fila.esperaLegivel(0)).toBe('0 min');
    expect(fila.esperaLegivel(59)).toBe('59 min');
  });

  it('passa para horas a partir de 60 minutos', () => {
    expect(fila.esperaLegivel(60)).toBe('1 h');
    expect(fila.esperaLegivel(60 * 23)).toBe('23 h');
  });

  it('passa para dias a partir de 24 horas, no singular quando e um so', () => {
    expect(fila.esperaLegivel(60 * 24)).toBe('1 dia');
    expect(fila.esperaLegivel(60 * 24 * 4)).toBe('4 dias');
  });

  it('marca como espera longa a partir de tres dias', () => {
    expect(fila.esperaLonga(60 * 24 * 3 - 1)).toBeFalse();
    expect(fila.esperaLonga(60 * 24 * 3)).toBeTrue();
  });

  it('abre na aba de pendentes e troca para a de avaliadas', () => {
    expect(fila.aba()).toBe('pendentes');

    fila.abrirAba('avaliadas');

    expect(fila.aba()).toBe('avaliadas');
  });

  it('conta as duas listas separadamente', () => {
    fila.pendentes.set([pendente('s1'), pendente('s2')]);
    fila.avaliadas.set([avaliada('s3', 'APROVADO')]);

    expect(fila.total()).toBe(2);
    expect(fila.totalAvaliadas()).toBe(1);
  });
});

function pendente(submissaoId: string): PendenteDeAvaliacao {
  return {
    submissaoId,
    etapaId: 'etapa-1',
    etapaNome: 'Titulo do Artigo',
    faseNome: 'Aprendiz de Titulo',
    alunoNome: 'Aluno Um',
    numeroVersao: 1,
    enviadaEm: '2026-08-29T12:00:00Z',
    esperandoHaMinutos: 30,
  };
}

function avaliada(submissaoId: string, decisao: Decisao): AvaliacaoRealizada {
  return {
    submissaoId,
    etapaId: 'etapa-1',
    etapaNome: 'Titulo do Artigo',
    alunoNome: 'Aluno Um',
    numeroVersao: 2,
    enviadaEm: '2026-08-29T12:00:00Z',
    decisao,
    comentario: 'Ficou bom.',
    avaliadoEm: '2026-08-30T12:00:00Z',
  };
}

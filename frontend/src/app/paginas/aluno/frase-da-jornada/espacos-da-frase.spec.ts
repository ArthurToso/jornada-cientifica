import { PosicaoDaFrase } from '../../../nucleo/modelos';
import { contarConquistadas, juntarFrase, montarEspacos } from './espacos-da-frase';

function posicao(ordem: number, conquistada: boolean, texto: string | null): PosicaoDaFrase {
  return { faseId: `fase-${ordem}`, faseOrdem: ordem, conquistada, texto };
}

describe('espacos-da-frase', () => {
  it('sem nenhuma fase conquistada: a atual em andamento, as outras bloqueadas e a ultima especial', () => {
    const posicoes = [posicao(1, false, null), posicao(2, false, null), posicao(3, false, null)];

    const espacos = montarEspacos(posicoes, 'fase-1');

    expect(espacos.map((e) => e.situacao)).toEqual(['atual', 'bloqueado', 'especial']);
    expect(espacos[0].legenda).toBe('Fase 1 · em andamento');
    expect(contarConquistadas(posicoes)).toBe(0);
  });

  it('a fase conquistada mostra o trecho', () => {
    const posicoes = [posicao(1, true, 'Grandes'), posicao(2, false, null), posicao(3, false, null)];

    const espacos = montarEspacos(posicoes, 'fase-2');

    expect(espacos.map((e) => e.situacao)).toEqual(['ganho', 'atual', 'especial']);
    expect(espacos[0].texto).toBe('Grandes');
    expect(espacos[0].legenda).toBe('Fase 1 · conquistada');
    expect(contarConquistadas(posicoes)).toBe(1);
  });

  it('fase concluida sem trecho cadastrado fica "sem palavra"', () => {
    const espacos = montarEspacos([posicao(1, true, null), posicao(2, false, null)], 'fase-2');

    expect(espacos[0].situacao).toBe('sem-palavra');
    expect(espacos[0].texto).toBeNull();
    expect(espacos[0].legenda).toBe('Fase 1 · concluída');
  });

  it('com todas conquistadas, a ultima tambem mostra o trecho', () => {
    const posicoes = [posicao(1, true, 'Grandes'), posicao(2, true, 'ideias'), posicao(3, true, 'escritas.')];

    const espacos = montarEspacos(posicoes, null);

    expect(espacos.map((e) => e.situacao)).toEqual(['ganho', 'ganho', 'ganho']);
    expect(contarConquistadas(posicoes)).toBe(3);
  });

  it('juntarFrase segue a ordem das fases e pula a fase sem trecho', () => {
    const posicoes = [
      posicao(3, true, 'escritas.'),
      posicao(1, true, 'Grandes'),
      posicao(2, true, null),
    ];

    expect(juntarFrase(posicoes)).toBe('Grandes escritas.');
  });

  it('juntarFrase ignora fase nao conquistada', () => {
    expect(juntarFrase([posicao(1, true, 'Grandes'), posicao(2, false, null)])).toBe('Grandes');
  });
});

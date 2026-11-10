import { PosicaoDaFrase } from '../../../nucleo/modelos';

/**
 * Como cada espaco da faixa aparece (canvas, pagina "Frase da jornada", opcao A):
 * - ganho: fase concluida, com o trecho;
 * - sem-palavra: fase concluida, mas o professor nao cadastrou trecho para ela;
 * - atual: a fase em andamento ("? ? ?");
 * - bloqueado: fase que ainda vem (cadeado);
 * - especial: a ultima fase, ainda nao concluida (cadeado roxo, como no mapa).
 */
export type SituacaoDoEspaco = 'ganho' | 'sem-palavra' | 'atual' | 'bloqueado' | 'especial';

export interface EspacoDaFrase {
  faseId: string;
  ordem: number;
  situacao: SituacaoDoEspaco;
  /** O trecho; so existe na situacao "ganho". */
  texto: string | null;
  /** O que aparece embaixo do espaco: "Fase 1 · conquistada". */
  legenda: string;
}

/**
 * Funcao pura, testada sem Angular. A fase atual vem da trilha (`faseAtualId`, decidida
 * pelo backend); quem diz se a fase foi conquistada e o backend da gamificacao.
 *
 * "Ultima" sai da maior ordem que veio do banco, e nao de um 5 fixo (RNF14).
 */
export function montarEspacos(posicoes: PosicaoDaFrase[], faseAtualId: string | null): EspacoDaFrase[] {
  let maiorOrdem = 0;
  for (const posicao of posicoes) {
    if (posicao.faseOrdem > maiorOrdem) {
      maiorOrdem = posicao.faseOrdem;
    }
  }

  const espacos: EspacoDaFrase[] = [];
  for (const posicao of posicoes) {
    const situacao = situacaoDoEspaco(posicao, faseAtualId, maiorOrdem);
    let texto: string | null = null;
    if (situacao === 'ganho') {
      texto = posicao.texto;
    }
    espacos.push({
      faseId: posicao.faseId,
      ordem: posicao.faseOrdem,
      situacao,
      texto,
      legenda: legendaDoEspaco(posicao.faseOrdem, situacao),
    });
  }
  return espacos;
}

/** Quantas fases o aluno ja conquistou: o "1 de 5" no topo da faixa. */
export function contarConquistadas(posicoes: PosicaoDaFrase[]): number {
  let total = 0;
  for (const posicao of posicoes) {
    if (posicao.conquistada) {
      total = total + 1;
    }
  }
  return total;
}

/**
 * A frase inteira, para a conclusao da jornada: os trechos das fases conquistadas, na
 * ordem, separados por espaco. Fase sem trecho e pulada (decisao de 10/11/2026).
 */
export function juntarFrase(posicoes: PosicaoDaFrase[]): string {
  const ordenadas = [...posicoes].sort((a, b) => a.faseOrdem - b.faseOrdem);
  const trechos: string[] = [];
  for (const posicao of ordenadas) {
    if (posicao.conquistada && posicao.texto !== null) {
      trechos.push(posicao.texto);
    }
  }
  return trechos.join(' ');
}

function situacaoDoEspaco(posicao: PosicaoDaFrase, faseAtualId: string | null, maiorOrdem: number): SituacaoDoEspaco {
  if (posicao.conquistada) {
    if (posicao.texto === null) {
      return 'sem-palavra';
    }
    return 'ganho';
  }
  if (posicao.faseId === faseAtualId) {
    return 'atual';
  }
  if (posicao.faseOrdem === maiorOrdem) {
    return 'especial';
  }
  return 'bloqueado';
}

function legendaDoEspaco(ordem: number, situacao: SituacaoDoEspaco): string {
  if (situacao === 'ganho') {
    return `Fase ${ordem} · conquistada`;
  }
  if (situacao === 'sem-palavra') {
    return `Fase ${ordem} · concluída`;
  }
  if (situacao === 'atual') {
    return `Fase ${ordem} · em andamento`;
  }
  return `Fase ${ordem}`;
}

import { EstadoFase, FaseNaTrilha } from '../../../nucleo/modelos';
import { montarMapa } from './posicoes-do-mapa';

function fase(ordem: number, estado: EstadoFase, desbloqueada: boolean): FaseNaTrilha {
  return {
    id: `f${ordem}`,
    ordem,
    nome: `Fase ${ordem}`,
    descricao: '',
    tempoEstimadoMinutos: 60,
    xpConclusao: 100,
    desbloqueada,
    estado,
    totalEtapas: 1,
    etapasAprovadas: 0,
    etapas: [],
  };
}

function trilha(quantidade: number, ordemAtual: number): FaseNaTrilha[] {
  const fases: FaseNaTrilha[] = [];
  for (let ordem = 1; ordem <= quantidade; ordem++) {
    if (ordem < ordemAtual) {
      fases.push(fase(ordem, 'CONCLUIDA', true));
    } else if (ordem === ordemAtual) {
      fases.push(fase(ordem, 'EM_ANDAMENTO', true));
    } else {
      fases.push(fase(ordem, 'NAO_INICIADA', false));
    }
  }
  return fases;
}

describe('montarMapa', () => {
  it('com 5 fases, poe as medalhas nas posicoes do canvas', () => {
    const mapa = montarMapa(trilha(5, 2), 'f2');

    const xs = mapa.medalhas.map((medalha) => medalha.x);
    const ys = mapa.medalhas.map((medalha) => medalha.y);
    expect(xs).toEqual([158, 375, 592, 809, 1026]);
    expect(ys).toEqual([290, 240, 295, 250, 275]);
    expect(mapa.medalhas.map((medalha) => medalha.situacao)).toEqual([
      'conquistada',
      'atual',
      'bloqueada',
      'bloqueada',
      'bloqueada',
    ]);
  });

  it('com 3 ou 7 fases, redistribui as medalhas sem mudar codigo', () => {
    const tres = montarMapa(trilha(3, 1), 'f1');
    expect(tres.medalhas.map((medalha) => medalha.x)).toEqual([158, 592, 1026]);

    const sete = montarMapa(trilha(7, 4), 'f4');
    expect(sete.medalhas.length).toBe(7);
    expect(sete.medalhas[0].x).toBe(158);
    expect(sete.medalhas[6].x).toBe(1026);
    expect(sete.medalhas[6].y).toBe(275);
  });

  it('o caminho solido vai da primeira ate a fase atual, e o tracejado segue dali', () => {
    const mapa = montarMapa(trilha(5, 3), 'f3');
    const atual = mapa.medalhas[2];

    expect(mapa.caminhoFeito.startsWith('M158 290')).toBeTrue();
    expect(mapa.caminhoFeito.endsWith(`${atual.x} ${atual.y}`)).toBeTrue();
    expect(mapa.caminhoFuturo.startsWith(`M${atual.x} ${atual.y}`)).toBeTrue();
  });

  it('da destaque de tamanho a fase atual e a ultima', () => {
    const mapa = montarMapa(trilha(5, 2), 'f2');
    expect(mapa.medalhas.map((medalha) => medalha.tamanho)).toEqual([80, 108, 72, 72, 88]);
  });
});

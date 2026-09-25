import { FaseNaTrilha } from '../../../nucleo/modelos';

/*
 * Geometria do mapa da trilha (design.md secao 8), tirada do canvas (Dashboard):
 * medalhas espalhadas numa largura de 1184, em onda, ligadas por curvas.
 *
 * Tudo aqui e calculado a partir da QUANTIDADE de fases que veio do banco (RNF14):
 * com 5 fases, os numeros batem com o canvas; com 3 ou 7, as medalhas se redistribuem
 * sem mudar codigo. As unidades sao as do viewBox do SVG; a tela converte para % da
 * caixa, e a caixa encolhe ate caber em 1280px (RNF12).
 */
export const LARGURA_DO_MAPA = 1184;
/** Faixa vertical do mapa que aparece na tela (do selo "Voce esta aqui" ate os rotulos). */
export const TOPO_DO_MAPA = 130;
export const ALTURA_DO_MAPA = 250;

const MARGEM_LATERAL = 158;
/** Onda do canvas: baixo, alto, baixo, alto... A ultima medalha fica no meio (275). */
const ONDA = [290, 240, 295, 250];
const ALTURA_DA_ULTIMA = 275;
/** Alcas horizontais das curvas: 90 de 220 no canvas, ou 41% do espacamento. */
const PROPORCAO_DA_ALCA = 90 / 220;

export type SituacaoNoMapa = 'conquistada' | 'atual' | 'aberta' | 'bloqueada';

export interface MedalhaNoMapa {
  fase: FaseNaTrilha;
  situacao: SituacaoNoMapa;
  ehUltima: boolean;
  /** Centro da medalha, em unidades do viewBox. */
  x: number;
  y: number;
  /** Lado da medalha (quadrada), em unidades do viewBox. */
  tamanho: number;
}

export interface MapaDaTrilha {
  medalhas: MedalhaNoMapa[];
  /** Caminho solido, da primeira fase ate a atual (atributo d do <path>). */
  caminhoFeito: string;
  /** Caminho tracejado, da atual ate a ultima. */
  caminhoFuturo: string;
  /** Distancia entre duas medalhas vizinhas, para o tamanho dos rotulos. */
  espacamento: number;
}

/**
 * Situacao de cada fase no mapa. A atual vem do backend (faseAtualId, RF11); as outras
 * saem dos campos da fase — a tela nao refaz nenhuma regra de progresso.
 */
export function situacaoDaFase(fase: FaseNaTrilha, faseAtualId: string | null): SituacaoNoMapa {
  if (fase.id === faseAtualId) {
    return 'atual';
  }
  if (!fase.desbloqueada) {
    return 'bloqueada';
  }
  if (fase.estado === 'CONCLUIDA') {
    return 'conquistada';
  }
  return 'aberta';
}

/** Tamanhos do canvas: a atual maior, a ultima com destaque, a bloqueada menor. */
function tamanhoDaMedalha(situacao: SituacaoNoMapa, ehUltima: boolean): number {
  if (situacao === 'atual') {
    return 108;
  }
  if (ehUltima) {
    return 88;
  }
  if (situacao === 'bloqueada') {
    return 72;
  }
  return 80;
}

function alturaNaOnda(indice: number, quantidade: number): number {
  if (quantidade > 1 && indice === quantidade - 1) {
    return ALTURA_DA_ULTIMA;
  }
  return ONDA[indice % ONDA.length];
}

/** Uma curva de Bezier por par de medalhas, com alcas horizontais (como o canvas). */
function caminhoEntre(pontos: MedalhaNoMapa[], alca: number): string {
  if (pontos.length < 2) {
    return '';
  }
  let d = `M${pontos[0].x} ${pontos[0].y}`;
  for (let i = 1; i < pontos.length; i++) {
    const anterior = pontos[i - 1];
    const atual = pontos[i];
    d += ` C ${anterior.x + alca} ${anterior.y}, ${atual.x - alca} ${atual.y}, ${atual.x} ${atual.y}`;
  }
  return d;
}

/**
 * Ate onde o caminho e solido: a fase atual. Sem fase atual (tudo o que abriu ja foi
 * concluido), vai ate a ultima fase desbloqueada.
 */
function indiceDoFimDoCaminhoFeito(medalhas: MedalhaNoMapa[]): number {
  let ultimaAberta = 0;
  for (let i = 0; i < medalhas.length; i++) {
    if (medalhas[i].situacao === 'atual') {
      return i;
    }
    if (medalhas[i].situacao !== 'bloqueada') {
      ultimaAberta = i;
    }
  }
  return ultimaAberta;
}

export function montarMapa(fases: FaseNaTrilha[], faseAtualId: string | null): MapaDaTrilha {
  const quantidade = fases.length;
  let espacamento = 0;
  if (quantidade > 1) {
    espacamento = (LARGURA_DO_MAPA - 2 * MARGEM_LATERAL) / (quantidade - 1);
  }

  const medalhas: MedalhaNoMapa[] = [];
  for (let i = 0; i < quantidade; i++) {
    const fase = fases[i];
    const situacao = situacaoDaFase(fase, faseAtualId);
    const ehUltima = i === quantidade - 1;
    let x = LARGURA_DO_MAPA / 2;
    if (quantidade > 1) {
      x = MARGEM_LATERAL + i * espacamento;
    }
    medalhas.push({
      fase: fase,
      situacao: situacao,
      ehUltima: ehUltima,
      x: x,
      y: alturaNaOnda(i, quantidade),
      tamanho: tamanhoDaMedalha(situacao, ehUltima),
    });
  }

  const alca = espacamento * PROPORCAO_DA_ALCA;
  const fim = indiceDoFimDoCaminhoFeito(medalhas);
  return {
    medalhas: medalhas,
    caminhoFeito: caminhoEntre(medalhas.slice(0, fim + 1), alca),
    caminhoFuturo: caminhoEntre(medalhas.slice(fim), alca),
    espacamento: espacamento,
  };
}

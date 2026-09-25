import { ChangeDetectionStrategy, Component, computed, input } from '@angular/core';

import { Icone } from '../../../compartilhado/icone/icone';
import { FaseNaTrilha } from '../../../nucleo/modelos';
import { imagemDaMedalha } from '../medalha-da-fase';
import {
  ALTURA_DO_MAPA,
  LARGURA_DO_MAPA,
  MedalhaNoMapa,
  TOPO_DO_MAPA,
  montarMapa,
} from './posicoes-do-mapa';

/** Uma medalha ja convertida para % da caixa do mapa, pronta para o template. */
interface MedalhaNaTela {
  medalha: MedalhaNoMapa;
  imagem: string;
  esquerda: number;
  topo: number;
  largura: number;
  rotuloEsquerda: number;
  rotuloTopo: number;
  rotuloLargura: number;
  seloTopo: number;
}

/**
 * Mapa da trilha no topo do dashboard (design.md secao 8, canvas Dashboard): cada fase
 * e a medalha dela, ligadas por um caminho solido ate a fase atual e tracejado depois.
 *
 * E um resumo visual e fica aria-hidden: a mesma informacao, com os botoes, esta na lista
 * de cards logo abaixo, que e o que o leitor de tela percorre.
 *
 * A geometria mora em posicoes-do-mapa.ts (funcao pura, testada sem Angular). Aqui ela
 * so vira porcentagem da caixa, para o mapa encolher inteiro quando a janela e menor.
 */
@Component({
  selector: 'jc-mapa-trilha',
  imports: [Icone],
  templateUrl: './mapa-trilha.html',
  styleUrl: './mapa-trilha.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class MapaTrilha {
  readonly fases = input.required<FaseNaTrilha[]>();
  readonly faseAtualId = input<string | null>(null);

  readonly viewBox = `0 ${TOPO_DO_MAPA} ${LARGURA_DO_MAPA} ${ALTURA_DO_MAPA}`;

  private readonly mapa = computed(() => montarMapa(this.fases(), this.faseAtualId()));

  readonly caminhoFeito = computed(() => this.mapa().caminhoFeito);
  readonly caminhoFuturo = computed(() => this.mapa().caminhoFuturo);

  readonly medalhas = computed<MedalhaNaTela[]>(() => {
    const mapa = this.mapa();
    // O rotulo ocupa 80% do espaco entre medalhas (170 de 220 no canvas).
    let larguraDoRotulo = mapa.espacamento * 0.8;
    if (mapa.medalhas.length === 1) {
      larguraDoRotulo = 220;
    }
    const lista: MedalhaNaTela[] = [];
    for (const medalha of mapa.medalhas) {
      const metade = medalha.tamanho / 2;
      lista.push({
        medalha: medalha,
        imagem: imagemDaMedalha(medalha.fase.ordem),
        esquerda: this.emPorcentoDaLargura(medalha.x - metade),
        topo: this.emPorcentoDaAltura(medalha.y - metade),
        largura: this.emPorcentoDaLargura(medalha.tamanho),
        rotuloEsquerda: this.emPorcentoDaLargura(medalha.x - larguraDoRotulo / 2),
        rotuloTopo: this.emPorcentoDaAltura(medalha.y + metade + 10),
        rotuloLargura: this.emPorcentoDaLargura(larguraDoRotulo),
        seloTopo: this.emPorcentoDaAltura(medalha.y - metade - 36),
      });
    }
    return lista;
  });

  private emPorcentoDaLargura(valor: number): number {
    return (valor / LARGURA_DO_MAPA) * 100;
  }

  private emPorcentoDaAltura(valor: number): number {
    return ((valor - TOPO_DO_MAPA) / ALTURA_DO_MAPA) * 100;
  }
}

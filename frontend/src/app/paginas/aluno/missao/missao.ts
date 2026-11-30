import { ChangeDetectionStrategy, Component, OnInit, computed, inject, signal } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';

import { AvisoRevisita } from '../../../compartilhado/aviso-revisita/aviso-revisita';
import { Botao } from '../../../compartilhado/botao/botao';
import { Stepper } from '../../../compartilhado/stepper/stepper';
import { JornadaService } from '../../../nucleo/jornada-service';
import { DetalheFase, EtapaNaFase } from '../../../nucleo/modelos';
import {
  destinoDaMissao,
  etapaAtualDaFase,
  faseEstaConcluida,
  passosDaEtapa,
  rotuloDaProducao,
} from '../passos-da-fase';
import { MISSAO_HABILITADA } from '../../../nucleo/configuracao';
import { QUANTIDADE_DE_TRECHOS, videoDaMissao } from '../video-da-missao';
import { Icone } from '../../../compartilhado/icone/icone';
import { Aviso } from '../../../compartilhado/aviso/aviso';
import { destinoVoltarParaFase, rotuloVoltarParaFase } from '../voltar-para-fase';
import { CabecalhoTela } from '../../../compartilhado/cabecalho-tela/cabecalho-tela';
import { PlayerDaMissao } from './player-da-missao/player-da-missao';

/**
 * Missao da fase: o trecho do video narrativo que abre a fase, passo 1 dos tres.
 * RF15, RF17, RF19, RF49, RF91. ADR-017.
 *
 * O video e opcional: nao comeca sozinho (o navegador bloqueia som automatico, e o
 * aluno escolhe quando assistir) e o botao para a producao fica sempre livre. Nada e
 * gravado sobre ter assistido; por isso nao existe "missao concluida".
 *
 * O video em si, com os controles e o aviso de arquivo que nao carregou, mora no
 * jc-player-da-missao (JC0132). Esta tela cuida do resto: fase, passos e navegacao.
 */
@Component({
  selector: 'jc-missao',
  imports: [Botao, Stepper, AvisoRevisita, Icone, Aviso, CabecalhoTela, PlayerDaMissao],
  templateUrl: './missao.html',
  styleUrl: './missao.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class Missao implements OnInit {
  private readonly rota = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly jornada = inject(JornadaService);

  private faseId = '';

  readonly fase = signal<DetalheFase | null>(null);
  readonly carregando = signal(true);
  readonly erro = signal<string | null>(null);

  /** A etapa que o aluno vai produzir depois da missao — a atual da fase, nao a primeira. */
  readonly etapaPrincipal = computed<EtapaNaFase | null>(() => etapaAtualDaFase(this.fase()));

  /** Video e capa do trecho desta fase, pela ordem dela. */
  readonly video = computed(() => videoDaMissao(this.fase()?.ordem ?? 1));

  /** "Missao · Capitulo 1 de 5", acima do titulo. */
  readonly rotuloDoCapitulo = computed(
    () => `Missão · Capítulo ${this.fase()?.ordem ?? 1} de ${QUANTIDADE_DE_TRECHOS}`,
  );

  /** Signal pelo mesmo motivo da introducao da fase: os testes ligam e desligam a chave. */
  readonly missaoHabilitada = signal(MISSAO_HABILITADA);

  readonly passos = computed(() =>
    passosDaEtapa(
      rotuloDaProducao(this.etapaPrincipal()),
      this.etapaPrincipal()?.estado ?? 'NAO_INICIADA',
      this.missaoHabilitada(),
    ),
  );

  /** Fase ja concluida: a missao e so consulta (RF49). */
  readonly revisitando = computed(() => faseEstaConcluida(this.fase()));

  /**
   * O rotulo do botao diz qual producao vem agora, seja ela texto ou arquivos. Na
   * revisita o botao leva ao resultado (destinoDaMissao), e o rotulo acompanha.
   */
  readonly rotuloDaEscrita = computed(() => {
    if (this.revisitando()) {
      return `Ver ${this.etapaPrincipal()?.nome ?? 'produção'} e feedback`;
    }
    return rotuloDaProducao(this.etapaPrincipal());
  });

  ngOnInit(): void {
    const faseId = this.rota.snapshot.paramMap.get('faseId');
    if (faseId === null) {
      this.router.navigate(['/aluno/dashboard']);
      return;
    }
    this.faseId = faseId;
    // Missao desligada (JC0128): nenhum botao leva ate aqui, mas o endereco continua
    // valendo para quem o digitar ou tiver um link antigo. Em vez de mostrar um palco
    // vazio, devolve o aluno para a introducao da fase.
    if (!this.missaoHabilitada()) {
      this.router.navigate(['/aluno/fases', faseId]);
      return;
    }
    this.carregar();
  }

  /** Link de voltar do topo: a introducao da fase (design.md secao 6). */
  destinoDoVoltar(): string[] {
    return destinoVoltarParaFase(this.faseId);
  }

  rotuloDoVoltar(fase: DetalheFase): string {
    return rotuloVoltarParaFase(fase);
  }

  voltarParaOrientacao(): void {
    this.router.navigate(['/aluno/fases', this.faseId]);
  }

  irParaEscrita(): void {
    const etapa = this.etapaPrincipal();
    const destino = destinoDaMissao(this.fase());
    if (etapa === null || destino === null) {
      return;
    }
    this.router.navigate(['/aluno/fases', this.faseId, 'etapas', etapa.id, destino]);
  }

  private carregar(): void {
    this.carregando.set(true);
    this.erro.set(null);

    this.jornada.obterDetalheDaFase(this.faseId).subscribe({
      next: (fase) => {
        this.fase.set(fase);
        this.carregando.set(false);
      },
      error: () => {
        this.erro.set('Não foi possível carregar a missão desta fase.');
        this.carregando.set(false);
      },
    });
  }
}

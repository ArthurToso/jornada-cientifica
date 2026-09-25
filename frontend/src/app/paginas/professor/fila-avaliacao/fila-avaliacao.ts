import { ChangeDetectionStrategy, Component, OnInit, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { DatePipe } from '@angular/common';
import { forkJoin } from 'rxjs';

import { BadgeEstado } from '../../../compartilhado/badge-estado/badge-estado';
import { Botao } from '../../../compartilhado/botao/botao';
import { Cartao } from '../../../compartilhado/cartao/cartao';
import { AvaliacaoService } from '../../../nucleo/avaliacao-service';
import { AvaliacaoRealizada, PendenteDeAvaliacao } from '../../../nucleo/modelos';
import { Icone } from '../../../compartilhado/icone/icone';
import { Aviso } from '../../../compartilhado/aviso/aviso';
import { CabecalhoTela } from '../../../compartilhado/cabecalho-tela/cabecalho-tela';
import { Vazio } from '../../../compartilhado/vazio/vazio';

/** Espera a partir da qual a linha fica destacada como atrasada. */
const MINUTOS_DE_ESPERA_LONGA = 60 * 24 * 3;

/** Qual das duas listas esta aberta. */
export type AbaDaFila = 'pendentes' | 'avaliadas';

/**
 * Fila de submissoes aguardando parecer e historico do que ja foi avaliado. RF26.
 *
 * A ordem das duas listas vem pronta do backend e nao e reordenada aqui: nas
 * pendentes, "quem esperou mais e atendido primeiro" e regra da fila, nao
 * preferencia de exibicao; nas avaliadas, a mais recente primeiro. Se a tela
 * ordenasse por conta propria, duas telas do mesmo sistema poderiam discordar
 * sobre quem e o proximo.
 *
 * O historico traz so os pareceres deste professor — o backend filtra pelo id do
 * token, a tela nao escolhe de quem sao.
 */
@Component({
  selector: 'jc-fila-avaliacao',
  imports: [Cartao, Botao, BadgeEstado, DatePipe, Icone, Aviso, CabecalhoTela, Vazio],
  templateUrl: './fila-avaliacao.html',
  styleUrl: './fila-avaliacao.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class FilaAvaliacao implements OnInit {
  private readonly avaliacoes = inject(AvaliacaoService);
  private readonly router = inject(Router);

  readonly pendentes = signal<PendenteDeAvaliacao[]>([]);
  readonly avaliadas = signal<AvaliacaoRealizada[]>([]);
  readonly aba = signal<AbaDaFila>('pendentes');

  readonly carregando = signal(true);
  readonly erro = signal<string | null>(null);

  readonly total = computed(() => this.pendentes().length);
  readonly totalAvaliadas = computed(() => this.avaliadas().length);

  readonly esperaMaisLonga = computed(() => {
    const fila = this.pendentes();
    if (fila.length === 0) {
      return 0;
    }
    // A fila ja vem da mais antiga para a mais nova: a primeira e a que mais esperou.
    return fila[0].esperandoHaMinutos;
  });

  ngOnInit(): void {
    this.carregar();
  }

  abrirAba(aba: AbaDaFila): void {
    this.aba.set(aba);
  }

  avaliar(pendente: PendenteDeAvaliacao): void {
    this.router.navigate(['/professor/avaliacoes', pendente.submissaoId]);
  }

  /** Reabre uma submissao ja avaliada: a mesma tela, em modo de leitura. */
  rever(avaliada: AvaliacaoRealizada): void {
    this.router.navigate(['/professor/avaliacoes', avaliada.submissaoId]);
  }

  atualizar(): void {
    this.carregar();
  }

  esperaLonga(minutos: number): boolean {
    return minutos >= MINUTOS_DE_ESPERA_LONGA;
  }

  esperaLegivel(minutos: number): string {
    if (minutos < 60) {
      return `${minutos} min`;
    }
    const horas = Math.floor(minutos / 60);
    if (horas < 24) {
      return `${horas} h`;
    }
    const dias = Math.floor(horas / 24);
    if (dias === 1) {
      return '1 dia';
    }
    return `${dias} dias`;
  }

  private carregar(): void {
    this.carregando.set(true);
    this.erro.set(null);

    // As duas chamadas sao independentes: forkJoin espera as duas e entrega
    // juntas, para as abas nunca mostrarem contagens de momentos diferentes.
    forkJoin({
      pendentes: this.avaliacoes.listarPendentes(),
      avaliadas: this.avaliacoes.listarAvaliadas(),
    }).subscribe({
      next: (resultado) => {
        this.pendentes.set(resultado.pendentes);
        this.avaliadas.set(resultado.avaliadas);
        this.carregando.set(false);
      },
      error: () => {
        this.erro.set('Não foi possível carregar a fila de avaliação.');
        this.carregando.set(false);
      },
    });
  }
}

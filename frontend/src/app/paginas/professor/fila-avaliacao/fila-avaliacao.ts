import { ChangeDetectionStrategy, Component, OnInit, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { DatePipe } from '@angular/common';

import { Botao } from '../../../compartilhado/botao/botao';
import { Cartao } from '../../../compartilhado/cartao/cartao';
import { AvaliacaoService } from '../../../nucleo/avaliacao-service';
import { PendenteDeAvaliacao } from '../../../nucleo/modelos';

/** Espera a partir da qual a linha fica destacada como atrasada. */
const MINUTOS_DE_ESPERA_LONGA = 60 * 24 * 3;

/**
 * Fila de submissoes aguardando parecer. RF26.
 *
 * A ordem (mais antigas primeiro) vem pronta do backend e nao e reordenada aqui:
 * "quem esperou mais e atendido primeiro" e regra da fila, nao preferencia de
 * exibicao. Se a tela ordenasse por conta propria, duas telas do mesmo sistema
 * poderiam discordar sobre quem e o proximo.
 */
@Component({
  selector: 'jc-fila-avaliacao',
  imports: [Cartao, Botao, DatePipe],
  templateUrl: './fila-avaliacao.html',
  styleUrl: './fila-avaliacao.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class FilaAvaliacao implements OnInit {
  private readonly avaliacoes = inject(AvaliacaoService);
  private readonly router = inject(Router);

  readonly pendentes = signal<PendenteDeAvaliacao[]>([]);
  readonly carregando = signal(true);
  readonly erro = signal<string | null>(null);

  readonly total = computed(() => this.pendentes().length);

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

  avaliar(pendente: PendenteDeAvaliacao): void {
    this.router.navigate(['/professor/avaliacoes', pendente.submissaoId]);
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

    this.avaliacoes.listarPendentes().subscribe({
      next: (pendentes) => {
        this.pendentes.set(pendentes);
        this.carregando.set(false);
      },
      error: () => {
        this.erro.set('Não foi possível carregar a fila de avaliação.');
        this.carregando.set(false);
      },
    });
  }
}

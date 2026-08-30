import { ChangeDetectionStrategy, Component, OnInit, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { DatePipe } from '@angular/common';

import { Botao } from '../../../compartilhado/botao/botao';
import { Cartao } from '../../../compartilhado/cartao/cartao';
import { AvaliacaoService } from '../../../nucleo/avaliacao-service';
import { PendenteDeAvaliacao } from '../../../nucleo/modelos';

/**
 * Fila de submissoes aguardando parecer. RF26.
 *
 * Esta tela e a menor possivel: ela existe para fechar o fluxo da Fase 1 ponta a
 * ponta (sem alguem avaliando, o aluno nunca sai de EM_ANALISE). As telas do
 * professor de verdade sao uma fatia propria, ainda a fazer.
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

  ngOnInit(): void {
    this.carregar();
  }

  abrir(pendente: PendenteDeAvaliacao): void {
    this.router.navigate(['/professor/avaliacoes', pendente.submissaoId]);
  }

  esperaLegivel(minutos: number): string {
    if (minutos < 60) {
      return minutos + ' min';
    }
    const horas = Math.floor(minutos / 60);
    if (horas < 24) {
      return horas + ' h';
    }
    return Math.floor(horas / 24) + ' dia(s)';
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

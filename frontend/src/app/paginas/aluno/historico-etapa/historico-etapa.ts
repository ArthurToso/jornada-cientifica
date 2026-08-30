import { ChangeDetectionStrategy, Component, OnInit, inject, signal } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { DatePipe } from '@angular/common';

import { BadgeEstado } from '../../../compartilhado/badge-estado/badge-estado';
import { Botao } from '../../../compartilhado/botao/botao';
import { Cartao } from '../../../compartilhado/cartao/cartao';
import { SubmissaoNoHistorico } from '../../../nucleo/modelos';
import { SubmissaoService } from '../../../nucleo/submissao-service';

/**
 * Todas as versões enviadas na etapa, com data, situação e o feedback recebido.
 *
 * A lista vem pronta do backend, da mais recente para a mais antiga, e ja marca
 * qual e a vigente (valorDoMomento). O frontend nao recalcula isso: a regra do
 * "valor do momento" mora num unico metodo de dominio no servidor (regra 4).
 */
@Component({
  selector: 'jc-historico-etapa',
  imports: [Cartao, Botao, BadgeEstado, DatePipe],
  templateUrl: './historico-etapa.html',
  styleUrl: './historico-etapa.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class HistoricoEtapa implements OnInit {
  private readonly rota = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly submissoes = inject(SubmissaoService);

  private faseId = '';
  private etapaId = '';

  readonly historico = signal<SubmissaoNoHistorico[]>([]);
  readonly carregando = signal(true);
  readonly erro = signal<string | null>(null);

  ngOnInit(): void {
    const faseId = this.rota.snapshot.paramMap.get('faseId');
    const etapaId = this.rota.snapshot.paramMap.get('etapaId');
    if (faseId === null || etapaId === null) {
      this.router.navigate(['/aluno/dashboard']);
      return;
    }
    this.faseId = faseId;
    this.etapaId = etapaId;
    this.carregar();
  }

  voltar(): void {
    this.router.navigate(['/aluno/fases', this.faseId, 'etapas', this.etapaId, 'resultado']);
  }

  private carregar(): void {
    this.carregando.set(true);
    this.erro.set(null);

    this.submissoes.listarHistorico(this.etapaId).subscribe({
      next: (historico) => {
        this.historico.set(historico);
        this.carregando.set(false);
      },
      error: () => {
        this.erro.set('Não foi possível carregar o histórico desta etapa.');
        this.carregando.set(false);
      },
    });
  }
}

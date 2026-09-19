import { ChangeDetectionStrategy, Component, OnInit, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';

import { Botao, VarianteBotao } from '../../../compartilhado/botao/botao';
import { Cartao } from '../../../compartilhado/cartao/cartao';
import { GamificacaoService } from '../../../nucleo/gamificacao-service';
import { JornadaService } from '../../../nucleo/jornada-service';
import { FaseNaTrilha, Trilha } from '../../../nucleo/modelos';

/**
 * Trilha das 5 fases com o XP acumulado. RF09, RF10, RF12, RF49.
 *
 * Duas chamadas, dois modulos: as fases vem de GET /api/jornada e o XP de
 * GET /api/gamificacao/conquistas (ADR-005). O XP e opcional na tela — se a chamada
 * de gamificacao falhar, a trilha ainda desenha.
 *
 * Fase bloqueada nao e clicavel: quem decide o desbloqueio e o backend
 * (campo `desbloqueada`), a tela so obedece.
 */
@Component({
  selector: 'jc-dashboard',
  imports: [Cartao, Botao],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class Dashboard implements OnInit {
  private readonly jornada = inject(JornadaService);
  private readonly gamificacao = inject(GamificacaoService);
  private readonly router = inject(Router);

  readonly trilha = signal<Trilha | null>(null);
  readonly carregando = signal(true);
  readonly erro = signal<string | null>(null);
  readonly xpTotal = computed(() => this.gamificacao.conquistas()?.xpTotal ?? null);

  ngOnInit(): void {
    this.carregar();
    this.gamificacao.recarregar();
  }

  abrirFase(fase: FaseNaTrilha): void {
    if (!fase.desbloqueada) {
      return;
    }
    this.router.navigate(['/aluno/fases', fase.id]);
  }

  /**
   * O texto do botao de cada fase desbloqueada. Fase concluida oferece "Revisitar"
   * (RF49): a rota e a mesma de abrir a fase, e o que muda la dentro e decidido pelo
   * estado que vem do backend (faseEstaConcluida), nao por um parametro na URL.
   * Fase bloqueada nao tem botao.
   */
  rotuloDaAcao(fase: FaseNaTrilha): string {
    if (fase.estado === 'CONCLUIDA') {
      return 'Revisitar';
    }
    return 'Abrir fase →';
  }

  /** Revisitar e acao secundaria: o destaque fica com a fase que o aluno ainda tem a fazer. */
  varianteDaAcao(fase: FaseNaTrilha): VarianteBotao {
    if (fase.estado === 'CONCLUIDA') {
      return 'secundario';
    }
    return 'primario';
  }

  rotuloDoEstado(fase: FaseNaTrilha): string {
    if (!fase.desbloqueada) {
      return 'Bloqueada';
    }
    switch (fase.estado) {
      case 'CONCLUIDA':
        return 'Concluída';
      case 'EM_ANDAMENTO':
        return 'Em andamento';
      default:
        return 'Disponível';
    }
  }

  private carregar(): void {
    this.carregando.set(true);
    this.erro.set(null);

    this.jornada.buscarTrilha().subscribe({
      next: (trilha) => {
        this.trilha.set(trilha);
        this.carregando.set(false);
      },
      error: () => {
        this.erro.set('Não foi possível carregar sua trilha.');
        this.carregando.set(false);
      },
    });
  }
}

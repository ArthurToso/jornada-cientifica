import { ChangeDetectionStrategy, Component, OnInit, computed, inject, signal } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { DatePipe } from '@angular/common';
import { forkJoin } from 'rxjs';

import { BadgeEstado } from '../../../compartilhado/badge-estado/badge-estado';
import { Botao } from '../../../compartilhado/botao/botao';
import { Cartao } from '../../../compartilhado/cartao/cartao';
import { ProducaoSubmissao } from '../../../compartilhado/producao-submissao/producao-submissao';
import { Stepper } from '../../../compartilhado/stepper/stepper';
import { GamificacaoService } from '../../../nucleo/gamificacao-service';
import { JornadaService } from '../../../nucleo/jornada-service';
import { EtapaNaFase, SubmissaoNoHistorico } from '../../../nucleo/modelos';
import { SubmissaoService } from '../../../nucleo/submissao-service';
import { passosDaFase1 } from '../passos-da-fase';

/**
 * O que o aluno ve depois de entregar. Uma tela so, tres situacoes, decididas
 * pelo estado que veio do backend:
 *
 *  - EM_ANALISE          -> aguardando avaliacao
 *  - APROVADA            -> feedback aprovado (RF30)
 *  - REVISAO_NECESSARIA  -> feedback com pedido de revisao (RF31, RF32)
 *
 * Sao tres situacoes e nao tres rotas de proposito: o aluno nao escolhe em qual
 * delas esta — quem escolhe e o parecer do professor. Uma rota por situacao
 * permitiria abrir "aprovado" sem ter sido aprovado.
 */
@Component({
  selector: 'jc-resultado-etapa',
  imports: [Cartao, Botao, Stepper, BadgeEstado, DatePipe, ProducaoSubmissao],
  templateUrl: './resultado-etapa.html',
  styleUrl: './resultado-etapa.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ResultadoEtapa implements OnInit {
  private readonly rota = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly jornada = inject(JornadaService);
  private readonly gamificacao = inject(GamificacaoService);
  private readonly submissoes = inject(SubmissaoService);

  private faseId = '';
  private etapaId = '';

  readonly etapa = signal<EtapaNaFase | null>(null);
  readonly historico = signal<SubmissaoNoHistorico[]>([]);
  readonly xpTotal = signal<number | null>(null);

  readonly carregando = signal(true);
  readonly erro = signal<string | null>(null);
  readonly confirmacaoAberta = signal(false);

  readonly estado = computed(() => this.etapa()?.estado ?? 'NAO_INICIADA');
  readonly passos = computed(() => passosDaFase1(this.estado()));

  /** A versao que representa o conteudo atual da etapa (regra 4, calculada no backend). */
  readonly vigente = computed<SubmissaoNoHistorico | null>(() => {
    const encontrada = this.historico().find((submissao) => submissao.valorDoMomento);
    return encontrada ?? this.historico()[0] ?? null;
  });

  readonly comentarioDoProfessor = computed(() => this.vigente()?.feedback?.comentario ?? null);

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

  atualizar(): void {
    this.carregar();
  }

  voltarAoMapa(): void {
    this.router.navigate(['/aluno/dashboard']);
  }

  reverOrientacao(): void {
    this.router.navigate(['/aluno/fases', this.faseId]);
  }

  verHistorico(): void {
    this.router.navigate(['/aluno/fases', this.faseId, 'etapas', this.etapaId, 'historico']);
  }

  /** Reenvio depois de um pedido de revisao: nao precisa de confirmacao. */
  tentarNovamente(): void {
    this.irParaEscrita();
  }

  /**
   * Editar um item ja aprovado exige confirmacao: a etapa volta para EM_ANALISE e
   * precisa de nova aprovacao do professor (regra 3). O aviso existe para o aluno
   * nao perder a aprovacao sem perceber.
   */
  pedirConfirmacaoDeEdicao(): void {
    this.confirmacaoAberta.set(true);
  }

  cancelarEdicao(): void {
    this.confirmacaoAberta.set(false);
  }

  confirmarEdicao(): void {
    this.confirmacaoAberta.set(false);
    this.irParaEscrita();
  }

  private irParaEscrita(): void {
    this.router.navigate(['/aluno/fases', this.faseId, 'etapas', this.etapaId, 'escrita']);
  }

  private carregar(): void {
    this.carregando.set(true);
    this.erro.set(null);

    // A gamificacao entra no forkJoin porque esta tela mostra o XP logo depois de uma
    // aprovacao: buscar as conquistas aqui garante o numero ja atualizado.
    forkJoin({
      fase: this.jornada.obterDetalheDaFase(this.faseId),
      historico: this.submissoes.listarHistorico(this.etapaId),
      trilha: this.jornada.buscarTrilha(),
      conquistas: this.gamificacao.buscarConquistas(),
    }).subscribe({
      next: (resultado) => {
        const etapaDaRota =
          resultado.fase.etapas.find((candidata) => candidata.id === this.etapaId) ?? null;
        this.etapa.set(etapaDaRota);
        this.historico.set(resultado.historico);
        this.xpTotal.set(resultado.conquistas.xpTotal);
        this.carregando.set(false);
      },
      error: () => {
        this.erro.set('Não foi possível carregar o resultado desta etapa.');
        this.carregando.set(false);
      },
    });
  }
}

import { ChangeDetectionStrategy, Component, OnInit, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';

import { Botao, VarianteBotao } from '../../../compartilhado/botao/botao';
import { GamificacaoService } from '../../../nucleo/gamificacao-service';
import { JornadaService } from '../../../nucleo/jornada-service';
import { EtapaNaTrilha, FaseNaTrilha, PosicaoDaFrase, Trilha } from '../../../nucleo/modelos';
import { Icone, NomeIcone } from '../../../compartilhado/icone/icone';
import { Aviso } from '../../../compartilhado/aviso/aviso';
import { CabecalhoTela } from '../../../compartilhado/cabecalho-tela/cabecalho-tela';
import { FraseDaJornada } from '../frase-da-jornada/frase-da-jornada';
import { MapaTrilha } from '../mapa-trilha/mapa-trilha';
import { SituacaoNoMapa, situacaoDaFase } from '../mapa-trilha/posicoes-do-mapa';
import { emblemaDaFase } from '../medalha-da-fase';

/**
 * Trilha das fases: o mapa com as medalhas e os cards de cada fase. RF09, RF10, RF11,
 * RF12, RF49.
 *
 * Duas chamadas, dois modulos: as fases vem de GET /api/jornada e o XP de
 * GET /api/gamificacao/conquistas (ADR-005). O XP e opcional na tela — se a chamada
 * de gamificacao falhar, a trilha ainda desenha. A frase da jornada (RF89) segue a mesma
 * regra: e uma terceira chamada, e sem ela a faixa simplesmente nao aparece.
 *
 * Fase bloqueada nao e clicavel: quem decide o desbloqueio e o backend
 * (campo `desbloqueada`), a tela so obedece. Vale o mesmo para a fase atual, que vem
 * pronta em `faseAtualId` — a tela nao refaz a conta de onde o aluno parou.
 */
@Component({
  selector: 'jc-dashboard',
  imports: [Botao, Icone, Aviso, CabecalhoTela, MapaTrilha, FraseDaJornada],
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

  /** Null enquanto carrega ou se a chamada falhar: a faixa so aparece com resposta. */
  readonly frase = signal<PosicaoDaFrase[] | null>(null);

  /**
   * "Fase 2 de 5 em andamento", como no canvas. O total sai da trilha que veio do banco
   * (RNF14), nunca de um 5 fixo. Sem fase atual (tudo concluido), nao ha rotulo.
   */
  readonly rotuloDoTopo = computed<string | null>(() => {
    const trilha = this.trilha();
    if (trilha === null) {
      return null;
    }
    let ordemAtual = 0;
    for (const fase of trilha.fases) {
      if (fase.id === trilha.faseAtualId) {
        ordemAtual = fase.ordem;
      }
    }
    if (ordemAtual === 0) {
      return null;
    }
    return `Fase ${ordemAtual} de ${trilha.fases.length} em andamento`;
  });

  ngOnInit(): void {
    this.carregar();
    this.gamificacao.recarregar();
    this.carregarFrase();
  }

  abrirFase(fase: FaseNaTrilha): void {
    if (!fase.desbloqueada) {
      return;
    }
    this.router.navigate(['/aluno/fases', fase.id]);
  }

  /** A fase que o aluno retoma agora (RF11). A resposta vem do backend, nao daqui. */
  ehFaseAtual(fase: FaseNaTrilha): boolean {
    return this.trilha()?.faseAtualId === fase.id;
  }

  /**
   * A ultima fase da trilha (O Criador de Artigos) ganha a cor do que e especial
   * (design.md secao 4). "Ultima" sai da maior ordem vinda do banco, e nao de um
   * numero 5 fixo no codigo: a quantidade de fases e configuravel (RNF14).
   */
  ehFaseFinal(fase: FaseNaTrilha): boolean {
    const trilha = this.trilha();
    if (trilha === null) {
      return false;
    }
    let maiorOrdem = 0;
    for (const outra of trilha.fases) {
      if (outra.ordem > maiorOrdem) {
        maiorOrdem = outra.ordem;
      }
    }
    return fase.ordem === maiorOrdem;
  }

  /**
   * O texto do botao de cada fase desbloqueada.
   *
   * "Continuar" na fase atual (RF11) e testado primeiro. Hoje isso nunca entra em
   * conflito com "Revisitar", porque SequenciaDeFases nao elege fase concluida como
   * atual; a ordem esta escrita para que a tela continue coerente se essa regra mudar.
   *
   * Fase concluida oferece "Revisitar" (RF49): a rota e a mesma de abrir a fase, e o que
   * muda la dentro e decidido pelo estado que vem do backend (faseEstaConcluida), nao por
   * um parametro na URL. Fase bloqueada nao tem botao.
   */
  rotuloDaAcao(fase: FaseNaTrilha): string {
    if (this.ehFaseAtual(fase)) {
      return 'Continuar';
    }
    if (fase.estado === 'CONCLUIDA') {
      return 'Revisitar';
    }
    return 'Abrir fase';
  }

  /**
   * So a fase atual tem botao primario. Antes toda fase nao concluida era primaria, e
   * cinco botoes azuis na mesma tela nao dizem ao aluno onde ele parou — que e
   * exatamente o que RF11 pede.
   */
  varianteDaAcao(fase: FaseNaTrilha): VarianteBotao {
    if (this.ehFaseAtual(fase)) {
      return 'primario';
    }
    return 'secundario';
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

  /**
   * Situacao da fase no card e no mapa — a mesma funcao para os dois, para o card
   * nunca dizer "bloqueada" onde o mapa mostra a medalha colorida.
   */
  situacaoDe(fase: FaseNaTrilha): SituacaoNoMapa {
    return situacaoDaFase(fase, this.trilha()?.faseAtualId ?? null);
  }

  /** "Fase 2 · Você está aqui", "Fase 1 · Concluída" (canvas). */
  rotuloDoCard(fase: FaseNaTrilha): string {
    const situacao = this.situacaoDe(fase);
    if (situacao === 'atual') {
      return `Fase ${fase.ordem} · Você está aqui`;
    }
    if (this.ehFaseFinal(fase) && situacao === 'bloqueada') {
      return `Fase ${fase.ordem} · Fase final`;
    }
    return `Fase ${fase.ordem} · ${this.rotuloDoEstado(fase)}`;
  }

  /** Selo "Emblema" so na fase cujo emblema o aluno ja ganhou (vem da gamificacao). */
  temEmblema(fase: FaseNaTrilha): boolean {
    const emblema = emblemaDaFase(this.gamificacao.conquistas(), fase.ordem);
    if (emblema === null) {
      return false;
    }
    return emblema.obtido;
  }

  /** Icone do selo de cada etapa no card da fase atual (design.md secao 4). */
  iconeDaEtapa(etapa: EtapaNaTrilha): NomeIcone | null {
    switch (etapa.estado) {
      case 'APROVADA':
        return 'check';
      case 'REVISAO_NECESSARIA':
        return 'alerta';
      case 'EM_ANALISE':
        return 'relogio';
      default:
        return null;
    }
  }

  /** O que vem depois do nome no selo da etapa: "Introdução · revisar", como no canvas. */
  complementoDaEtapa(etapa: EtapaNaTrilha): string {
    switch (etapa.estado) {
      case 'REVISAO_NECESSARIA':
        return ' · revisar';
      case 'EM_ANALISE':
        return ' · em análise';
      default:
        return '';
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

  /** Erro aqui nao vira aviso: a frase e um extra da trilha, como o XP. */
  private carregarFrase(): void {
    this.gamificacao.buscarFrase().subscribe({
      next: (posicoes) => this.frase.set(posicoes),
      error: () => this.frase.set(null),
    });
  }
}

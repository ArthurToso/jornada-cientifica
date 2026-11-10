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
import {
  Conquistas,
  DetalheFase,
  EmblemaConquista,
  EtapaNaFase,
  FaseNaTrilha,
  SubmissaoNoHistorico,
  Trilha,
} from '../../../nucleo/modelos';
import { SubmissaoService } from '../../../nucleo/submissao-service';
import { juntarFrase } from '../frase-da-jornada/espacos-da-frase';
import { descricaoDaMedalha, emblemaDaFase, imagemDaMedalha } from '../medalha-da-fase';
import {
  etapaAtualDaFase,
  faseEstaConcluida,
  passosDaEtapa,
  rotuloDaProducao,
  telaDeProducao,
} from '../passos-da-fase';
import { MISSAO_HABILITADA } from '../../../nucleo/configuracao';
import { Icone } from '../../../compartilhado/icone/icone';
import { Aviso } from '../../../compartilhado/aviso/aviso';
import { Modal } from '../../../compartilhado/modal/modal';
import { destinoVoltarParaFase, rotuloVoltarParaFase } from '../voltar-para-fase';
import { CabecalhoTela } from '../../../compartilhado/cabecalho-tela/cabecalho-tela';
import { Vazio } from '../../../compartilhado/vazio/vazio';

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
  imports: [
    Cartao,
    Botao,
    Stepper,
    BadgeEstado,
    DatePipe,
    ProducaoSubmissao,
    Icone,
    Aviso,
    Modal,
    CabecalhoTela,
    Vazio,
  ],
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

  readonly fase = signal<DetalheFase | null>(null);
  readonly etapa = signal<EtapaNaFase | null>(null);
  readonly historico = signal<SubmissaoNoHistorico[]>([]);
  readonly xpTotal = signal<number | null>(null);
  readonly conquistas = signal<Conquistas | null>(null);
  readonly trilha = signal<Trilha | null>(null);

  /**
   * A frase da jornada (RF89), mostrada inteira so na conclusao da jornada (opcao E do
   * canvas). Vazia enquanto carrega, se a chamada falhar ou se nenhuma fase tem trecho.
   */
  readonly fraseCompleta = signal('');

  readonly carregando = signal(true);
  readonly erro = signal<string | null>(null);
  readonly confirmacaoAberta = signal(false);

  readonly estado = computed(() => this.etapa()?.estado ?? 'NAO_INICIADA');
  readonly passos = computed(() =>
    passosDaEtapa(rotuloDaProducao(this.etapa()), this.estado(), MISSAO_HABILITADA),
  );

  /**
   * A etapa para onde o aluno segue depois desta, ou null quando nao ha para onde ir
   * (esta e a ultima producao da fase, ou ele ainda esta nesta mesma etapa).
   *
   * Quem aponta e o backend, em etapaAtualId — a tela nao decide a ordem. Enquanto a
   * etapa atual for esta, o botao nao aparece: e o caso de revisao pendente, em que o
   * aluno tem de ficar onde esta.
   */
  readonly proximaEtapa = computed<EtapaNaFase | null>(() => {
    const fase = this.fase();
    if (fase === null || fase.etapaAtualId === null) {
      return null;
    }
    if (fase.etapaAtualId === this.etapa()?.id) {
      return null;
    }
    return etapaAtualDaFase(fase);
  });

  /**
   * Normalmente o proximo passo esta adiante, mas se uma etapa ANTERIOR voltou para
   * revisao, ela vira a atual de novo — e ai o aluno esta voltando, nao avancando.
   */
  readonly rotuloDaProximaEtapa = computed(() => {
    const proxima = this.proximaEtapa();
    if (proxima === null) {
      return '';
    }
    const ordemAtual = this.etapa()?.ordem ?? 0;
    if (proxima.ordem < ordemAtual) {
      return `Voltar para: ${proxima.nome}`;
    }
    return `Continuar para: ${proxima.nome}`;
  });

  /**
   * A etapa seguinte a esta na lista da fase, que ja vem ordenada. Null quando esta e a
   * ultima. A tela so escolhe a vizinha; se ela esta liberada, quem diz e o backend.
   */
  private readonly etapaSeguinte = computed<EtapaNaFase | null>(() => {
    const fase = this.fase();
    const atual = this.etapa();
    if (fase === null || atual === null) {
      return null;
    }
    const posicao = fase.etapas.findIndex((candidata) => candidata.id === atual.id);
    if (posicao === -1 || posicao === fase.etapas.length - 1) {
      return null;
    }
    return fase.etapas[posicao + 1];
  });

  /**
   * Enquanto esta etapa espera o professor, a seguinte ainda fechada: a tela avisa que
   * ela abre depois da aprovacao (JC0089). Null quando nao ha seguinte ou quando ela ja
   * esta liberada.
   */
  readonly etapaSeguinteAguardandoAprovacao = computed<EtapaNaFase | null>(() => {
    const seguinte = this.etapaSeguinte();
    if (seguinte === null || seguinte.desbloqueada) {
      return null;
    }
    return seguinte;
  });

  /**
   * Enquanto esta etapa espera o professor (EM_ANALISE), a producao seguinte da fase,
   * se o aluno ja pode trabalhar nela. Null quando nao ha o que oferecer.
   *
   * Desde a JC0089 a seguinte so libera com esta aprovada, entao aqui, com esta em
   * analise, ela quase nunca aparece. O caso que sobra e o de quem ja tinha comecado a
   * seguinte pela regra antiga: ela continua liberada, e sem esta porta o aluno acabaria
   * de enviar e so veria "Voltar ao inicio".
   *
   * Etapa seguinte ja entregue (EM_ANALISE ou APROVADA) nao entra: ali nao ha o que
   * continuar, e o caminho para ve-la e a lista da fase.
   */
  readonly etapaSeguinteLiberada = computed<EtapaNaFase | null>(() => {
    const seguinte = this.etapaSeguinte();
    if (seguinte === null || !seguinte.desbloqueada) {
      return null;
    }
    if (seguinte.estado === 'EM_ANALISE' || seguinte.estado === 'APROVADA') {
      return null;
    }
    return seguinte;
  });

  /**
   * Decide mostrar a medalha. Antes ela aparecia em toda aprovacao, mas aprovar uma
   * etapa intermediaria nao da emblema — so fechar a fase da.
   *
   * Esta tela nao mostra o aviso de revisita: ela e tambem onde o aluno cai logo apos a
   * aprovacao que fecha a fase, e ali ele nao esta revisitando — acabou de concluir.
   * Nada no estado distingue os dois casos, entao o aviso fica so na introducao e na
   * missao, por onde a revisita entra.
   */
  readonly faseConcluida = computed(() => faseEstaConcluida(this.fase()));

  readonly emblema = computed<EmblemaConquista | null>(() => {
    const fase = this.fase();
    if (fase === null) {
      return null;
    }
    return emblemaDaFase(this.conquistas(), fase.ordem);
  });

  readonly imagemDaMedalha = computed(() => imagemDaMedalha(this.fase()?.ordem ?? 1));
  readonly descricaoDaMedalha = computed(() => descricaoDaMedalha(this.emblema(), this.fase()?.ordem ?? 1));

  /**
   * A fase de ordem seguinte, se ela ja abriu para o aluno — para a mensagem "Fase N
   * liberada". Quem decide o desbloqueio e o backend (DesbloqueioDeFases); a tela so le
   * a flag que veio na trilha. Null na ultima fase e quando a seguinte segue fechada
   * (hoje, uma fase seguinte sem etapa cadastrada nao abre).
   */
  readonly faseSeguinteLiberada = computed<FaseNaTrilha | null>(() => {
    const fase = this.fase();
    const trilha = this.trilha();
    if (fase === null || trilha === null) {
      return null;
    }
    const seguinte = trilha.fases.find((candidata) => candidata.ordem === fase.ordem + 1);
    if (seguinte === undefined || !seguinte.desbloqueada) {
      return null;
    }
    return seguinte;
  });

  /**
   * A fase concluida e a ultima da trilha: a jornada acabou (JC0127). "Ultima" vem da
   * trilha que o backend devolve, e nao de um numero fixo, porque as fases sao
   * cadastradas no banco (RNF14). Uma fase seguinte ainda bloqueada tambem conta: a
   * jornada so acaba quando nao existe fase depois desta.
   */
  readonly jornadaConcluida = computed(() => {
    const fase = this.fase();
    const trilha = this.trilha();
    if (fase === null || trilha === null || !this.faseConcluida()) {
      return false;
    }
    for (const candidata of trilha.fases) {
      if (candidata.ordem > fase.ordem) {
        return false;
      }
    }
    return true;
  });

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

  /** Link de voltar do topo: a introducao da fase (design.md secao 6). */
  destinoDoVoltar(): string[] {
    return destinoVoltarParaFase(this.faseId);
  }

  rotuloDoVoltarDaEtapa(): string {
    const fase = this.fase();
    if (fase === null) {
      return 'Voltar à fase';
    }
    return rotuloVoltarParaFase(fase);
  }

  voltarAoMapa(): void {
    this.router.navigate(['/aluno/dashboard']);
  }

  reverOrientacao(): void {
    this.router.navigate(['/aluno/fases', this.faseId]);
  }

  /**
   * Leva ao preview do artigo inteiro, onde fica o botao de exportar para o Overleaf
   * (JC0126). A exportacao fica so la, para o download e o tratamento de erro nao se
   * repetirem em duas telas.
   */
  verArtigoParaExportar(): void {
    const fase = this.fase();
    if (fase === null) {
      return;
    }
    this.router.navigate(['/aluno/artigo/preview'], { queryParams: { fase: fase.ordem, voltar: fase.id } });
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

  /**
   * Segue para a proxima producao da fase (RF25). Vai direto para a tela de producao,
   * e nao para a introducao da fase: a missao interativa e da fase inteira e o aluno
   * ja passou por ela para chegar ate aqui.
   */
  irParaProximaEtapa(): void {
    const proxima = this.proximaEtapa();
    if (proxima === null) {
      return;
    }
    this.irParaProducaoDe(proxima);
  }

  /** Mesmo destino de irParaProximaEtapa, para o caso de a entrega ainda estar em analise. */
  irParaEtapaSeguinte(): void {
    const seguinte = this.etapaSeguinteLiberada();
    if (seguinte === null) {
      return;
    }
    this.irParaProducaoDe(seguinte);
  }

  private irParaProducaoDe(etapa: EtapaNaFase): void {
    this.router.navigate([
      '/aluno/fases',
      this.faseId,
      'etapas',
      etapa.id,
      telaDeProducao(etapa),
    ]);
  }

  private irParaEscrita(): void {
    const etapa = this.etapa();
    if (etapa === null) {
      return;
    }
    // Etapa de PDFs tem tela propria: mandar o aluno para a de texto mostraria um
    // campo de escrita que o servidor vai recusar.
    this.router.navigate([
      '/aluno/fases',
      this.faseId,
      'etapas',
      this.etapaId,
      telaDeProducao(etapa),
    ]);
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
        this.fase.set(resultado.fase);
        this.etapa.set(etapaDaRota);
        this.historico.set(resultado.historico);
        this.xpTotal.set(resultado.conquistas.xpTotal);
        this.conquistas.set(resultado.conquistas);
        this.trilha.set(resultado.trilha);
        this.carregando.set(false);
      },
      error: () => {
        this.erro.set('Não foi possível carregar o resultado desta etapa.');
        this.carregando.set(false);
      },
    });

    this.carregarFrase();
  }

  /**
   * Fora do forkJoin de proposito: a frase e um extra da conclusao. Se esta chamada
   * falhar, o resultado da etapa aparece do mesmo jeito, so sem a frase.
   */
  private carregarFrase(): void {
    this.gamificacao.buscarFrase().subscribe({
      next: (posicoes) => this.fraseCompleta.set(juntarFrase(posicoes)),
      error: () => this.fraseCompleta.set(''),
    });
  }
}

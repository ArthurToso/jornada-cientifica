import { ChangeDetectionStrategy, Component, OnInit, computed, inject, signal } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';

import { AvisoRevisita } from '../../../compartilhado/aviso-revisita/aviso-revisita';
import { BadgeEstado, rotuloDoEstado } from '../../../compartilhado/badge-estado/badge-estado';
import { Botao } from '../../../compartilhado/botao/botao';
import { Cartao } from '../../../compartilhado/cartao/cartao';
import { Stepper } from '../../../compartilhado/stepper/stepper';
import { ArquivoService } from '../../../nucleo/arquivo-service';
import { GamificacaoService } from '../../../nucleo/gamificacao-service';
import { JornadaService } from '../../../nucleo/jornada-service';
import { Arquivo, BeneficioDaFase, DetalheFase, EmblemaConquista, EtapaNaFase } from '../../../nucleo/modelos';
import { descricaoDaMedalha, emblemaDaFase, imagemDaMedalha } from '../medalha-da-fase';
import {
  destinoDaEtapa,
  etapaAtualDaFase,
  faseEstaConcluida,
  passosDaEtapa,
  rotuloDaProducao,
  telaDeProducao,
  TelaDeProducao,
} from '../passos-da-fase';
import { MISSAO_HABILITADA } from '../../../nucleo/configuracao';
import { Icone } from '../../../compartilhado/icone/icone';
import { Aviso } from '../../../compartilhado/aviso/aviso';
import { ItemAnexo } from '../../../compartilhado/item-anexo/item-anexo';
import { CabecalhoTela } from '../../../compartilhado/cabecalho-tela/cabecalho-tela';

/**
 * Abertura da fase: orientacao publicada pelo professor (com anexo), descricao,
 * tempo estimado, recompensa e o acesso a missao (o trecho do video da fase).
 * RF10, RF13, RF15, RF49.
 */
@Component({
  selector: 'jc-fase-introducao',
  imports: [
    Cartao,
    Botao,
    Stepper,
    BadgeEstado,
    AvisoRevisita,
    Icone,
    Aviso,
    ItemAnexo,
    CabecalhoTela,
  ],
  templateUrl: './fase-introducao.html',
  styleUrl: './fase-introducao.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class FaseIntroducao implements OnInit {
  private readonly rota = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly jornada = inject(JornadaService);
  private readonly arquivos = inject(ArquivoService);
  private readonly gamificacao = inject(GamificacaoService);

  readonly fase = signal<DetalheFase | null>(null);
  /** Os beneficios do professor para esta fase (RF13). Vazio enquanto nao chega. */
  readonly beneficios = signal<BeneficioDaFase[]>([]);
  readonly carregando = signal(true);
  readonly erro = signal<string | null>(null);
  readonly baixandoAnexoId = signal<string | null>(null);

  /**
   * A etapa que guia o stepper e o botao de acao: a que o backend diz ser a atual,
   * nao a primeira da fase. Numa fase de varias producoes (a 2 tem tres), fixar a
   * primeira deixaria o aluno preso nela para sempre.
   */
  readonly etapaPrincipal = computed<EtapaNaFase | null>(() => etapaAtualDaFase(this.fase()));

  /**
   * A chave da missao (JC0128) vira signal aqui, e nao e lida direto da constante, para
   * o computed abaixo acompanhar quando um teste a liga — com a constante, os testes so
   * conseguiriam ver o modo em que o build foi feito.
   */
  readonly missaoHabilitada = signal(MISSAO_HABILITADA);

  readonly passos = computed(() =>
    passosDaEtapa(
      rotuloDaProducao(this.etapaPrincipal()),
      this.etapaPrincipal()?.estado ?? 'NAO_INICIADA',
      this.missaoHabilitada(),
    ),
  );

  /** Fase ja concluida: a tela e a mesma, so com o aviso de revisita no topo (RF49). */
  readonly revisitando = computed(() => faseEstaConcluida(this.fase()));

  /**
   * O emblema que esta fase concede, para o cartao de recompensa. Le o signal que o
   * GamificacaoService ja mantem para o menu lateral, em vez de entrar no carregamento
   * da fase: se a gamificacao falhar, a fase abre do mesmo jeito, so sem o nome.
   */
  readonly emblema = computed<EmblemaConquista | null>(() => {
    const fase = this.fase();
    if (fase === null) {
      return null;
    }
    return emblemaDaFase(this.gamificacao.conquistas(), fase.ordem);
  });

  readonly imagemDaMedalha = computed(() => imagemDaMedalha(this.fase()?.ordem ?? 1));
  readonly descricaoDaMedalha = computed(() => descricaoDaMedalha(this.emblema(), this.fase()?.ordem ?? 1));

  ngOnInit(): void {
    const faseId = this.rota.snapshot.paramMap.get('faseId');
    if (faseId === null) {
      this.router.navigate(['/aluno/dashboard']);
      return;
    }
    this.gamificacao.garantirConquistasCarregadas();
    this.carregar(faseId);
  }

  baixarAnexo(anexo: Arquivo): void {
    this.baixandoAnexoId.set(anexo.id);
    this.arquivos.baixar(anexo.id, anexo.nomeOriginal).subscribe({
      next: () => this.baixandoAnexoId.set(null),
      error: () => {
        this.baixandoAnexoId.set(null);
        this.erro.set(`Não foi possível baixar "${anexo.nomeOriginal}".`);
      },
    });
  }

  abrirPreview(): void {
    const fase = this.fase();
    if (fase === null) {
      return;
    }
    this.router.navigate(['/aluno/artigo/preview'], {
      queryParams: { fase: fase.ordem, voltar: fase.id },
    });
  }

  /**
   * Encaminha o aluno para o passo em que ele esta na fase:
   *
   *   nunca comecou      -> missao (passo 1 da fase), ou a producao se a missao
   *                         estiver desligada (JC0128)
   *   comecou / revisao  -> escrita
   *   ja entregou        -> resultado
   *
   * A ordem introducao -> missao -> escrita -> feedback e a mesma do stepper
   * desenhado logo acima; se este metodo divergir do stepper, o aluno ve um
   * passo marcado como atual e o botao o joga em outro lugar.
   */
  irParaProximoPasso(): void {
    const etapa = this.etapaPrincipal();
    const destino = destinoDaEtapa(etapa?.estado ?? 'NAO_INICIADA', this.missaoHabilitada());
    if (destino === 'missao') {
      this.irParaMissao();
      return;
    }
    // destinoDaEtapa diz "produzir" ou "ver resultado"; qual e a TELA de producao
    // depende do formato que a etapa pede.
    if (destino === 'escrita' && etapa !== null) {
      this.irParaEtapa(telaDeProducao(etapa));
      return;
    }
    this.irParaEtapa(destino);
  }

  irParaMissao(): void {
    const fase = this.fase();
    if (fase === null) {
      return;
    }
    this.router.navigate(['/aluno/fases', fase.id, 'missao']);
  }

  /** Marca, na lista de etapas, em qual delas o aluno esta agora. */
  ehEtapaAtual(etapa: EtapaNaFase): boolean {
    return etapa.id === this.etapaPrincipal()?.id;
  }

  readonly rotuloDoEstado = rotuloDoEstado;

  /**
   * A etapa imediatamente antes desta na lista, que ja vem ordenada. Serve so para a
   * tela EXPLICAR um bloqueio ("abre após a aprovação de X"): quem decide se a etapa
   * esta liberada e o backend, pela flag desbloqueada (SequenciaDeEtapas, JC0089).
   */
  etapaAnterior(etapa: EtapaNaFase): EtapaNaFase | null {
    const fase = this.fase();
    if (fase === null) {
      return null;
    }
    const posicao = fase.etapas.findIndex((candidata) => candidata.id === etapa.id);
    if (posicao <= 0) {
      return null;
    }
    return fase.etapas[posicao - 1];
  }

  /**
   * Abre uma etapa direto pela lista, sem passar pelo botao principal da fase.
   *
   * Desde a JC0089 a etapa seguinte so libera quando a anterior foi aprovada, entao na
   * maioria das vezes a etapa liberada e a propria etapa atual. A porta continua para
   * dois casos: rever uma etapa ja entregue ("Ver") e a etapa que o aluno ja tinha
   * comecado pela regra antiga, que segue liberada mesmo com a anterior em analise.
   */
  abrirEtapa(etapa: EtapaNaFase): void {
    const fase = this.fase();
    if (fase === null || !etapa.desbloqueada) {
      return;
    }
    this.router.navigate(['/aluno/fases', fase.id, 'etapas', etapa.id, this.destinoDaLista(etapa)]);
  }

  rotuloDaEtapaNaLista(etapa: EtapaNaFase): string {
    if (etapa.estado === 'EM_ANALISE' || etapa.estado === 'APROVADA') {
      return 'Ver';
    }
    return 'Abrir';
  }

  /**
   * Da lista, uma etapa ja entregue leva ao resultado e uma ainda nao entregue leva a
   * tela de producao. A missao nao entra aqui: ela e da fase inteira e quem leva a ela
   * e o botao principal.
   */
  private destinoDaLista(etapa: EtapaNaFase): TelaDeProducao | 'resultado' {
    if (etapa.estado === 'EM_ANALISE' || etapa.estado === 'APROVADA') {
      return 'resultado';
    }
    return telaDeProducao(etapa);
  }

  /** A missao continua acessivel depois que o aluno ja passou por ela — se existir. */
  podeReverMissao(): boolean {
    if (!this.missaoHabilitada()) {
      return false;
    }
    return (this.etapaPrincipal()?.estado ?? 'NAO_INICIADA') !== 'NAO_INICIADA';
  }

  rotuloDaAcao(): string {
    // Na revisita o botao leva ao resultado da ultima etapa, onde ficam a producao
    // aprovada, o feedback e o historico � o rotulo diz isso, e nao so "feedback".
    if (this.revisitando()) {
      return 'Ver produções e feedback';
    }
    const estado = this.etapaPrincipal()?.estado ?? 'NAO_INICIADA';
    if (estado === 'EM_ANALISE') {
      return 'Ver situação da entrega';
    }
    if (estado === 'APROVADA') {
      return 'Ver feedback do professor';
    }
    if (estado === 'REVISAO_NECESSARIA') {
      return 'Enviar nova versão';
    }
    if (estado === 'EM_ANDAMENTO') {
      return rotuloDaProducao(this.etapaPrincipal());
    }
    if (!this.missaoHabilitada()) {
      return rotuloDaProducao(this.etapaPrincipal());
    }
    return 'Assistir à missão';
  }

  private irParaEtapa(destino: TelaDeProducao | 'resultado'): void {
    const fase = this.fase();
    const etapa = this.etapaPrincipal();
    if (fase === null || etapa === null) {
      return;
    }
    this.router.navigate(['/aluno/fases', fase.id, 'etapas', etapa.id, destino]);
  }

  /**
   * O 409 com codigo FASE_BLOQUEADA e o aluno tentando abrir pela URL uma fase que ainda
   * nao liberou (RF12) � ali vale dizer o motivo, em vez do erro generico. A checagem e
   * pelo CODIGO e nao pelo texto, como no erro-http-interceptor: mensagem e escrita para
   * humanos e pode mudar; codigo e contrato.
   */
  private mensagemDaFalha(falha: unknown): string {
    if (falha instanceof HttpErrorResponse && falha.error?.codigo === 'FASE_BLOQUEADA') {
      return 'Esta fase ainda não foi liberada. Conclua a fase anterior para abri-la.';
    }
    return 'Não foi possível carregar esta fase.';
  }


  /**
   * Largura da barra de etapas aprovadas: o progresso percentual da fase (RF10). E so a proporcao de dois numeros que ja vieram
   * do backend (aprovadas e total): a regra de quais etapas contam continua la.
   */
  percentualAprovado(aprovadas: number, total: number): number {
    if (total === 0) {
      return 0;
    }
    return (aprovadas / total) * 100;
  }

  private carregar(faseId: string): void {
    this.carregando.set(true);
    this.erro.set(null);
    this.carregarBeneficios(faseId);

    this.jornada.obterDetalheDaFase(faseId).subscribe({
      next: (fase) => {
        this.fase.set(fase);
        this.carregando.set(false);
      },
      error: (falha: unknown) => {
        this.erro.set(this.mensagemDaFalha(falha));
        this.carregando.set(false);
      },
    });
  }

  /**
   * Chamada separada da fase, e sem bloquear a tela: se falhar, a introducao aparece
   * inteira e so os beneficios ficam de fora. Beneficio e um extra; a fase e o essencial.
   */
  private carregarBeneficios(faseId: string): void {
    this.gamificacao.listarBeneficiosDaFase(faseId).subscribe({
      next: (beneficios) => this.beneficios.set(beneficios),
      error: () => this.beneficios.set([]),
    });
  }
}

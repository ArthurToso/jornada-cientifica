import { HttpErrorResponse } from '@angular/common/http';
import { ChangeDetectionStrategy, Component, OnInit, computed, inject, signal } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { forkJoin } from 'rxjs';

import { Botao } from '../../../compartilhado/botao/botao';
import { CampoTexto } from '../../../compartilhado/campo-texto/campo-texto';
import { Cartao } from '../../../compartilhado/cartao/cartao';
import { ConversaEtapa } from '../../../compartilhado/conversa-etapa/conversa-etapa';
import { Stepper } from '../../../compartilhado/stepper/stepper';
import { JornadaService } from '../../../nucleo/jornada-service';
import { EtapaNaFase, SubmissaoNoHistorico } from '../../../nucleo/modelos';
import { SubmissaoService } from '../../../nucleo/submissao-service';
import { passosDaFase1 } from '../passos-da-fase';

/**
 * Tarefa de escrita da etapa. RF21 (limites vindos da etapa), RF22 (contador),
 * RF23 (dicas), RF24 (envio para avaliacao).
 *
 * O campo ja vem preenchido com o valor do momento quando o aluno esta revisando
 * ou editando: e mais facil ajustar um texto existente do que redigitar tudo. O
 * envio NAO altera a submissao anterior — cria a versao seguinte (regra 1).
 *
 * A conversa da etapa (versoes enviadas + pareceres) fica aberta na propria
 * tela, acima do campo: o pedido de revisao do professor e a informacao que o
 * aluno mais precisa enquanto reescreve, e antes ela exigia abrir outra tela.
 */
@Component({
  selector: 'jc-tarefa-escrita',
  imports: [Cartao, Botao, CampoTexto, Stepper, ConversaEtapa],
  templateUrl: './tarefa-escrita.html',
  styleUrl: './tarefa-escrita.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class TarefaEscrita implements OnInit {
  private readonly rota = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly jornada = inject(JornadaService);
  private readonly submissoes = inject(SubmissaoService);

  private faseId = '';
  private etapaId = '';

  readonly etapa = signal<EtapaNaFase | null>(null);
  readonly versaoAtual = signal<number | null>(null);

  /** Como vem do backend: da versao mais recente para a mais antiga. */
  readonly historico = signal<SubmissaoNoHistorico[]>([]);

  readonly texto = signal('');
  readonly dicasAbertas = signal(false);

  readonly carregando = signal(true);
  readonly enviando = signal(false);
  readonly erro = signal<string | null>(null);

  readonly passos = computed(() => passosDaFase1(this.etapa()?.estado ?? 'NAO_INICIADA'));

  readonly quantidade = computed(() => this.texto().trim().length);

  readonly proximaVersao = computed(() => (this.versaoAtual() ?? 0) + 1);

  /**
   * A mesma lista, em ordem cronologica. A conversa se le de cima para baixo e
   * termina no ultimo parecer do professor, que fica encostado no campo de
   * escrita — a nova versao e a resposta a ele.
   */
  readonly conversa = computed(() => {
    const doMaisNovoAoMaisAntigo: SubmissaoNoHistorico[] = this.historico();
    const cronologica: SubmissaoNoHistorico[] = [...doMaisNovoAoMaisAntigo];
    cronologica.reverse();
    return cronologica;
  });

  /** Ha um pedido de revisao ainda sem resposta na versao mais recente. */
  readonly revisaoPendente = computed(() => {
    const maisRecente: SubmissaoNoHistorico | undefined = this.historico()[0];
    if (maisRecente === undefined || maisRecente.feedback === null) {
      return false;
    }
    return maisRecente.feedback.decisao === 'REVISAO_NECESSARIA';
  });

  readonly podeEnviar = computed(() => {
    const etapa = this.etapa();
    if (etapa === null || this.quantidade() === 0) {
      return false;
    }
    const abaixoDoMinimo = etapa.tamanhoMinimo !== null && this.quantidade() < etapa.tamanhoMinimo;
    const acimaDoMaximo = etapa.tamanhoMaximo !== null && this.quantidade() > etapa.tamanhoMaximo;
    return !abaixoDoMinimo && !acimaDoMaximo;
  });

  readonly tituloDaConversa = computed(() => {
    if (this.revisaoPendente()) {
      return 'O professor pediu ajustes na sua última versão';
    }
    return 'Suas entregas e os pareceres do professor';
  });

  /** Rotulo do botao: no reenvio, deixa explicito que vira uma nova versao. */
  readonly rotuloDoEnvio = computed(() => {
    if (this.versaoAtual() === null) {
      return 'Entregar título';
    }
    return 'Enviar versão ' + this.proximaVersao();
  });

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

  alternarDicas(): void {
    this.dicasAbertas.set(!this.dicasAbertas());
  }

  voltarParaOrientacao(): void {
    this.router.navigate(['/aluno/fases', this.faseId]);
  }

  enviar(): void {
    if (!this.podeEnviar()) {
      return;
    }
    this.enviando.set(true);
    this.erro.set(null);

    this.submissoes.submeter(this.etapaId, this.texto().trim()).subscribe({
      next: () => {
        this.enviando.set(false);
        // O envio muda o progresso da jornada: a trilha em cache ficou velha.
        this.jornada.recarregarTrilha();
        this.router.navigate(['/aluno/fases', this.faseId, 'etapas', this.etapaId, 'resultado']);
      },
      error: (erro: unknown) => {
        this.enviando.set(false);
        this.erro.set(mensagemDeErro(erro));
      },
    });
  }

  private carregar(): void {
    this.carregando.set(true);
    this.erro.set(null);

    // As duas chamadas sao independentes: forkJoin espera as duas e entrega
    // juntas, para a tela nao aparecer pela metade.
    forkJoin({
      fase: this.jornada.obterDetalheDaFase(this.faseId),
      historico: this.submissoes.listarHistorico(this.etapaId),
    }).subscribe({
      next: (resultado) => {
        const etapaDaRota =
          resultado.fase.etapas.find((candidata) => candidata.id === this.etapaId) ?? null;
        this.etapa.set(etapaDaRota);

        this.historico.set(resultado.historico);

        if (resultado.historico.length > 0) {
          this.versaoAtual.set(resultado.historico[0].numeroVersao);
          const vigente =
            resultado.historico.find((submissao) => submissao.valorDoMomento) ??
            resultado.historico[0];
          // conteudo e nulo so em submissao de ARQUIVOS, formato que esta tela nao
          // atende — o ?? '' existe para o compilador, nao para um caso real.
          this.texto.set(vigente.conteudo ?? '');
        }

        this.carregando.set(false);
      },
      error: () => {
        this.erro.set('Não foi possível carregar a tarefa.');
        this.carregando.set(false);
      },
    });
  }
}

function mensagemDeErro(erro: unknown): string {
  // O backend responde RFC 7807 (ProblemDetail): o campo `detail` traz a
  // mensagem de negocio, por exemplo o limite de caracteres da etapa.
  if (erro instanceof HttpErrorResponse && typeof erro.error?.detail === 'string') {
    return erro.error.detail;
  }
  return 'Não foi possível enviar sua produção. Tente novamente.';
}

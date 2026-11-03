import { HttpErrorResponse } from '@angular/common/http';
import { ChangeDetectionStrategy, Component, OnInit, ViewChild, computed, inject, signal } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { forkJoin } from 'rxjs';

import { Botao } from '../../../compartilhado/botao/botao';
import { CampoTexto } from '../../../compartilhado/campo-texto/campo-texto';
import { EditorRico, ModoDoEditor } from '../../../compartilhado/editor-rico/editor-rico';
import { Cartao } from '../../../compartilhado/cartao/cartao';
import { ConversaEtapa } from '../../../compartilhado/conversa-etapa/conversa-etapa';
import { DicasEtapa } from '../../../compartilhado/dicas-etapa/dicas-etapa';
import { Stepper } from '../../../compartilhado/stepper/stepper';
import { JornadaService } from '../../../nucleo/jornada-service';
import { DetalheFase, EtapaNaFase, ReferenciaBibliografica, SubmissaoNoHistorico } from '../../../nucleo/modelos';
import { SubmissaoService } from '../../../nucleo/submissao-service';
import { FiguraService } from '../../../nucleo/figura-service';
import { passosDaEtapa, rotuloDaProducao } from '../passos-da-fase';
import { MISSAO_HABILITADA } from '../../../nucleo/configuracao';
import { Icone } from '../../../compartilhado/icone/icone';
import { Aviso } from '../../../compartilhado/aviso/aviso';
import { destinoVoltarParaFase, rotuloVoltarParaFase } from '../voltar-para-fase';
import { CabecalhoTela } from '../../../compartilhado/cabecalho-tela/cabecalho-tela';
import { AuthService } from '../../../nucleo/auth/auth-service';
import { ArtigoService } from '../../../nucleo/artigo-service';

/**
 * Tarefa de escrita da etapa. RF20 (enunciado da etapa), RF21 (campo, contador e
 * limites vindos da etapa), RF22 (dicas contextuais), RF23 (voltar ao conteudo da fase
 * antes de enviar), RF24 (envio para avaliacao).
 *
 * O campo ja vem preenchido com o valor do momento quando o aluno esta revisando
 * ou editando: e mais facil ajustar um texto existente do que redigitar tudo. O
 * envio NAO altera a submissao anterior � cria a versao seguinte (regra 1).
 *
 * A conversa da etapa (versoes enviadas + pareceres) fica aberta na propria
 * tela, acima do campo: o pedido de revisao do professor e a informacao que o
 * aluno mais precisa enquanto reescreve, e antes ela exigia abrir outra tela.
 */
@Component({
  selector: 'jc-tarefa-escrita',
  imports: [
    Cartao,
    Botao,
    CampoTexto,
    EditorRico,
    Stepper,
    ConversaEtapa,
    DicasEtapa,
    Icone,
    Aviso,
    CabecalhoTela,
  ],
  templateUrl: './tarefa-escrita.html',
  styleUrl: './tarefa-escrita.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class TarefaEscrita implements OnInit {
  @ViewChild(EditorRico) private editorRico?: EditorRico;
  private readonly rota = inject(ActivatedRoute);
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  private readonly jornada = inject(JornadaService);
  private readonly submissoes = inject(SubmissaoService);
  private readonly figuras = inject(FiguraService);
  private readonly artigo = inject(ArtigoService);

  private faseId = '';
  private etapaId = '';

  /** Nome de quem esta logado, para as iniciais do avatar na conversa. */
  readonly nomeDoUsuario = computed(() => this.auth.usuario()?.nomeCompleto ?? null);
  /** Para a foto de perfil no avatar da conversa (JC0064). */
  readonly idDoUsuario = computed(() => this.auth.usuario()?.id ?? null);

  readonly etapa = signal<EtapaNaFase | null>(null);
  /** A fase da etapa: so o nome e a ordem, para o link de voltar do topo. */
  private readonly fase = signal<DetalheFase | null>(null);
  readonly versaoAtual = signal<number | null>(null);

  /** Como vem do backend: da versao mais recente para a mais antiga. */
  readonly historico = signal<SubmissaoNoHistorico[]>([]);

  readonly texto = signal('');

  /**
   * O Delta ja gravado, entregue ao editor UMA vez quando a tela carrega. Depois
   * disso o editor e o dono do conteudo � ver o Javadoc de EditorRico sobre por que
   * carregar e emitir sao entradas separadas.
   */
  readonly conteudoInicial = signal<string | null>(null);

  /**
   * Caracteres do texto que o aluno escreveu no editor rico, emitidos pelo proprio
   * editor. Nao da para deduzir de texto(), que ali guarda o JSON do Delta.
   */
  readonly caracteresDoEditor = signal(0);

  readonly ehTextoRico = computed(() => this.etapa()?.tipoProducao === 'TEXTO_RICO');

  /**
   * A etapa do titulo do artigo: etapa 1 da Fase 1, o mesmo criterio que o backend usa
   * para montar o artigo (MontagemArtigoService). Ela usa a barra reduzida do editor e
   * nao mostra citacao de fonte nem figura, que nao cabem num titulo.
   */
  readonly ehTitulo = computed(() => this.fase()?.ordem === 1 && this.etapa()?.ordem === 1);

  readonly modoDoEditor = computed<ModoDoEditor>(() => {
    if (this.ehTitulo()) {
      return 'titulo';
    }
    return 'academico';
  });

  readonly carregando = signal(true);
  readonly enviando = signal(false);
  readonly erro = signal<string | null>(null);
  readonly arquivoDaFigura = signal<File | null>(null);
  readonly legendaDaFigura = signal('');
  readonly fonteDaFigura = signal('');
  readonly enviandoFigura = signal(false);
  readonly referencias = signal<ReferenciaBibliografica[]>([]);
  readonly referenciaSelecionada = signal('');
  readonly novoTipo = signal<ReferenciaBibliografica['tipo']>('ARTIGO');
  readonly novoTitulo = signal('');
  readonly novosAutores = signal('');
  readonly novoAno = signal('');
  readonly novoVeiculo = signal('');
  readonly novoDoi = signal('');
  readonly novaUrl = signal('');
  readonly cadastrandoReferencia = signal(false);

  readonly passos = computed(() =>
    passosDaEtapa(rotuloDaProducao(this.etapa()), this.etapa()?.estado ?? 'NAO_INICIADA', MISSAO_HABILITADA),
  );

  /**
   * O que os limites da etapa contam. Em TEXTO_CURTO e o proprio campo; em
   * TEXTO_RICO e o texto extraido do Delta, porque texto() ali e JSON. O servidor
   * aplica exatamente o mesmo criterio (ConteudoRico.extrairTextoSimples) � se os
   * dois divergissem, a tela liberaria o botao e o envio seria recusado.
   */
  readonly quantidade = computed(() => {
    if (this.ehTextoRico()) {
      return this.caracteresDoEditor();
    }
    return this.texto().trim().length;
  });

  readonly proximaVersao = computed(() => (this.versaoAtual() ?? 0) + 1);

  /**
   * A mesma lista, em ordem cronologica. A conversa se le de cima para baixo e
   * termina no ultimo parecer do professor, que fica encostado no campo de
   * escrita � a nova versao e a resposta a ele.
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
      return 'Entregar ' + (this.etapa()?.nome ?? 'produção');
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

  voltarParaOrientacao(): void {
    this.router.navigate(['/aluno/fases', this.faseId]);
  }

  enviar(): void {
    if (!this.podeEnviar()) {
      return;
    }
    this.enviando.set(true);
    this.erro.set(null);

    // Em TEXTO_RICO o texto ja e o JSON do Delta: trim() nele mexeria no JSON, nao
    // no que o aluno escreveu.
    const conteudo = this.ehTextoRico() ? this.texto() : this.texto().trim();

    this.submissoes.submeter(this.etapaId, conteudo).subscribe({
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

  escolherFigura(evento: Event): void {
    this.arquivoDaFigura.set((evento.target as HTMLInputElement).files?.[0] ?? null);
  }

  inserirFigura(campoArquivo: HTMLInputElement): void {
    const arquivo = this.arquivoDaFigura();
    const etapa = this.etapa();
    if (arquivo === null || etapa === null || this.legendaDaFigura().trim().length === 0) {
      return;
    }
    this.enviandoFigura.set(true);
    this.erro.set(null);
    this.figuras.cadastrar(etapa.id, arquivo, this.legendaDaFigura(), this.fonteDaFigura()).subscribe({
      next: (figura) => {
        this.editorRico?.inserirFigura(figura.id);
        this.enviandoFigura.set(false);
        this.arquivoDaFigura.set(null);
        this.legendaDaFigura.set('');
        this.fonteDaFigura.set('');
        campoArquivo.value = '';
      },
      error: () => {
        this.enviandoFigura.set(false);
        this.erro.set('Não foi possível adicionar a figura.');
      },
    });
  }

  inserirCitacao(): void {
    const id = this.referenciaSelecionada();
    if (id) this.editorRico?.inserirCitacao(id);
  }

  cadastrarReferencia(): void {
    const titulo = this.novoTitulo().trim();
    const autores = this.novosAutores().trim();
    if (!titulo || !autores || (this.novoTipo() === 'SITE' && !/^https?:\/\//.test(this.novaUrl().trim()))) {
      this.erro.set('Informe título, autores e, para sites, uma URL http(s).');
      return;
    }
    this.cadastrandoReferencia.set(true);
    this.erro.set(null);
    this.artigo.cadastrarReferencia({
      titulo, autores, tipo: this.novoTipo(),
      ano: this.novoAno() ? Number(this.novoAno()) : null,
      veiculo: this.novoVeiculo().trim() || null,
      doi: this.novoDoi().trim() || null,
      url: this.novaUrl().trim() || null,
    }).subscribe({
      next: (referencia) => {
        this.referencias.update((atuais) => [...atuais, referencia]);
        this.referenciaSelecionada.set(referencia.id);
        this.novoTitulo.set('');
        this.novosAutores.set('');
        this.novoAno.set('');
        this.novoVeiculo.set('');
        this.novoDoi.set('');
        this.novaUrl.set('');
        this.cadastrandoReferencia.set(false);
      },
      error: (erro: unknown) => {
        this.cadastrandoReferencia.set(false);
        this.erro.set(mensagemDeErro(erro));
      },
    });
  }

  abrirPreview(): void {
    this.router.navigate(['/aluno/artigo/preview'], { queryParams: { fase: 5, voltar: this.faseId } });
  }

  private carregar(): void {
    this.carregando.set(true);
    this.erro.set(null);

    // As duas chamadas sao independentes: forkJoin espera as duas e entrega
    // juntas, para a tela nao aparecer pela metade.
    forkJoin({
      fase: this.jornada.obterDetalheDaFase(this.faseId),
      historico: this.submissoes.listarHistorico(this.etapaId),
      referencias: this.artigo.referencias(),
    }).subscribe({
      next: (resultado) => {
        const etapaDaRota =
          resultado.fase.etapas.find((candidata) => candidata.id === this.etapaId) ?? null;
        this.etapa.set(etapaDaRota);
        this.fase.set(resultado.fase);
        this.referencias.set(resultado.referencias);

        this.historico.set(resultado.historico);

        if (resultado.historico.length > 0) {
          this.versaoAtual.set(resultado.historico[0].numeroVersao);
          const vigente =
            resultado.historico.find((submissao) => submissao.valorDoMomento) ??
            resultado.historico[0];
          // conteudo e nulo so em submissao de ARQUIVOS, formato que esta tela nao
          // atende � o ?? '' existe para o compilador, nao para um caso real.
          this.texto.set(vigente.conteudo ?? '');
          if (vigente.formato === 'TEXTO_RICO') {
            this.conteudoInicial.set(vigente.conteudo);
          } else if (this.ehTextoRico()) {
            // Versao enviada quando a etapa ainda era TEXTO_CURTO (o titulo, antes da
            // V41). Sem esta conversao o editor abriria vazio e texto() guardaria texto
            // puro, que o servidor recusa numa etapa de texto rico.
            const delta = textoPuroComoDelta(vigente.conteudo ?? '');
            this.texto.set(delta);
            this.conteudoInicial.set(delta);
          }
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

/** Um paragrafo sem formatacao. Todo Delta do Quill termina com a quebra da ultima linha. */
function textoPuroComoDelta(texto: string): string {
  return JSON.stringify({ ops: [{ insert: texto + '\n' }] });
}

function mensagemDeErro(erro: unknown): string {
  // O backend responde RFC 7807 (ProblemDetail): o campo `detail` traz a
  // mensagem de negocio, por exemplo o limite de caracteres da etapa.
  if (erro instanceof HttpErrorResponse && typeof erro.error?.detail === 'string') {
    return erro.error.detail;
  }
  return 'Não foi possível enviar sua produção. Tente novamente.';
}

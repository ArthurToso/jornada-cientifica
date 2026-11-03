import { HttpErrorResponse } from '@angular/common/http';
import { ChangeDetectionStrategy, Component, OnInit, computed, inject, signal } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { forkJoin } from 'rxjs';

import { Botao } from '../../../compartilhado/botao/botao';
import { Cartao } from '../../../compartilhado/cartao/cartao';
import { ConversaEtapa } from '../../../compartilhado/conversa-etapa/conversa-etapa';
import { DicasEtapa } from '../../../compartilhado/dicas-etapa/dicas-etapa';
import { Stepper } from '../../../compartilhado/stepper/stepper';
import { JornadaService } from '../../../nucleo/jornada-service';
import { DetalheFase, EtapaNaFase, SubmissaoNoHistorico } from '../../../nucleo/modelos';
import { SubmissaoService } from '../../../nucleo/submissao-service';
import { passosDaEtapa, rotuloDaProducao } from '../passos-da-fase';
import { MISSAO_HABILITADA } from '../../../nucleo/configuracao';
import { Icone } from '../../../compartilhado/icone/icone';
import { Aviso } from '../../../compartilhado/aviso/aviso';
import { ItemAnexo } from '../../../compartilhado/item-anexo/item-anexo';
import { destinoVoltarParaFase, rotuloVoltarParaFase } from '../voltar-para-fase';
import { CabecalhoTela } from '../../../compartilhado/cabecalho-tela/cabecalho-tela';
import { AuthService } from '../../../nucleo/auth/auth-service';

/** 50 MB: o mesmo limite de spring.servlet.multipart.max-file-size (RNF06). */
const TAMANHO_MAXIMO_BYTES = 50 * 1024 * 1024;

/** Um PDF na tela: ou subindo, ou ja no servidor com id, ou com erro. */
export interface ArquivoNaTela {
  nome: string;
  tamanhoBytes: number;
  percentual: number;
  /** Preenchido quando o upload termina; e o id que vai na submissão. */
  id: string | null;
  erro: string | null;
  /** Veio da ultima entrega (numero da versao), e nao de um upload desta visita. */
  daVersao: number | null;
}

/**
 * Entrega dos artigos de referencia da Fase 2. RF88, RF22, RF24.
 *
 * A tela tem duas etapas, e essa separacao e o ponto principal dela: subir um PDF
 * NAO entrega nada. Cada arquivo sobe numa requisicao propria (o servidor aceita um
 * por vez — ver SubmissaoController.subirArquivo), e so o botao de entregar cria a
 * submissao, com os ids de tudo que subiu. Por isso o aluno pode subir, conferir a
 * lista, tirar um que errou e so entao entregar.
 *
 * Enquanto ele nao entrega, os arquivos ficam no servidor sem dono — a limitacao
 * conhecida e aceita que esta anotada no controller.
 *
 * REVISAO (JC0079): quando ja existe uma entrega, a lista abre com os PDFs da versao
 * mais recente, e o aluno tira e acrescenta a partir dela. Reaproveitar o id de um PDF
 * ja entregue e permitido pelo backend (SubmissaoService.validarUmArquivo so confere
 * autor e tipo). Tirar um PDF da lista NAO o apaga: ele so fica de fora da versao
 * nova, e a versao anterior continua com ele no historico (regras 1 e 2).
 *
 * Os limites (de 3 a 5 na Fase 2) vem da etapa, em tamanhoMinimo e tamanhoMaximo,
 * que aqui contam ARQUIVOS (RNF14). Nenhum numero fixo nesta tela.
 */
@Component({
  selector: 'jc-tarefa-arquivos',
  imports: [Cartao, Botao, ConversaEtapa, DicasEtapa, Stepper, Icone, Aviso, ItemAnexo, CabecalhoTela],
  templateUrl: './tarefa-arquivos.html',
  styleUrl: './tarefa-arquivos.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class TarefaArquivos implements OnInit {
  private readonly rota = inject(ActivatedRoute);
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  private readonly jornada = inject(JornadaService);
  private readonly submissoes = inject(SubmissaoService);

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

  readonly arquivos = signal<ArquivoNaTela[]>([]);

  readonly carregando = signal(true);
  readonly enviando = signal(false);
  readonly erro = signal<string | null>(null);

  /** Ordem cronologica: a conversa termina no ultimo parecer do professor. */
  readonly conversa = computed(() => {
    const cronologica: SubmissaoNoHistorico[] = [...this.historico()];
    cronologica.reverse();
    return cronologica;
  });

  readonly proximaVersao = computed(() => (this.versaoAtual() ?? 0) + 1);

  readonly passos = computed(() =>
    passosDaEtapa(rotuloDaProducao(this.etapa()), this.etapa()?.estado ?? 'NAO_INICIADA', MISSAO_HABILITADA),
  );

  /** Os que terminaram de subir. Sao esses que entram na submissão. */
  readonly prontos = computed(() => this.arquivos().filter((arquivo) => arquivo.id !== null));

  readonly subindoAlgum = computed(() =>
    this.arquivos().some((arquivo) => arquivo.id === null && arquivo.erro === null),
  );

  readonly minimo = computed(() => this.etapa()?.tamanhoMinimo ?? 0);

  /** Nulo quando a etapa nao tem maximo cadastrado: ai nao ha teto na tela. */
  readonly maximo = computed(() => this.etapa()?.tamanhoMaximo ?? null);

  readonly faltam = computed(() => Math.max(0, this.minimo() - this.prontos().length));

  /**
   * Quantos passam do maximo. So acontece quando a ultima entrega foi feita com um
   * limite maior (antes da JC0079 eram ate 10): a lista vem cheia e o aluno precisa
   * tirar alguns antes de entregar.
   */
  readonly sobram = computed(() => {
    const maximo = this.maximo();
    if (maximo === null) {
      return 0;
    }
    return Math.max(0, this.prontos().length - maximo);
  });

  /**
   * Arquivos que ocupam vaga: os prontos e os que ainda estao subindo. Os que deram
   * erro nao contam, porque nao vao na entrega.
   */
  readonly ocupados = computed(() => this.arquivos().filter((arquivo) => arquivo.erro === null).length);

  readonly listaCheia = computed(() => {
    const maximo = this.maximo();
    if (maximo === null) {
      return false;
    }
    return this.ocupados() >= maximo;
  });

  readonly podeEntregar = computed(
    () => !this.subindoAlgum() && this.faltam() === 0 && this.sobram() === 0 && !this.enviando(),
  );

  readonly rotuloDoEnvio = computed(() => {
    if (this.versaoAtual() === null) {
      return 'Entregar';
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

  aoEscolherArquivos(evento: Event): void {
    const campo = evento.target as HTMLInputElement;
    const escolhidos = Array.from(campo.files ?? []);
    // Limpar o input e obrigatorio: sem isso, escolher o mesmo arquivo de novo
    // (depois de remove-lo da lista) nao dispara evento nenhum.
    campo.value = '';

    // Um por um, conferindo a vaga a cada volta: subirUm poe o arquivo na lista na
    // hora, entao o proximo da escolha ja ve a lista com ele.
    for (const arquivo of escolhidos) {
      if (this.listaCheia()) {
        this.erro.set(
          `A etapa aceita no máximo ${this.maximo()} artigos. "${arquivo.name}" ficou de fora.`,
        );
        continue;
      }
      this.subirUm(arquivo);
    }
  }

  /**
   * So tira da tela, e vale igual para o PDF que veio da ultima entrega e para o que
   * acabou de subir. Nada e apagado: o PDF da versao anterior continua nela, e o que
   * subiu agora fica no servidor sem dono — nao ha endpoint para apagar, e producao
   * de aluno nao e excluivel de qualquer forma.
   */
  removerDaLista(nome: string): void {
    this.arquivos.set(this.arquivos().filter((arquivo) => arquivo.nome !== nome));
  }

  entregar(): void {
    if (!this.podeEntregar()) {
      return;
    }

    const ids: string[] = [];
    for (const arquivo of this.prontos()) {
      if (arquivo.id !== null) {
        ids.push(arquivo.id);
      }
    }

    this.enviando.set(true);
    this.erro.set(null);

    this.submissoes.submeterArquivos(this.etapaId, ids).subscribe({
      next: () => {
        this.enviando.set(false);
        // A entrega muda o progresso da jornada: a trilha em cache ficou velha.
        this.jornada.recarregarTrilha();
        this.router.navigate(['/aluno/fases', this.faseId, 'etapas', this.etapaId, 'resultado']);
      },
      error: (erro: unknown) => {
        this.enviando.set(false);
        this.erro.set(mensagemDeErro(erro, 'Não foi possível entregar os artigos.'));
      },
    });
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


  private subirUm(arquivo: File): void {
    if (arquivo.size > TAMANHO_MAXIMO_BYTES) {
      this.erro.set(`"${arquivo.name}" passa de 50 MB, o limite aceito pelo servidor.`);
      return;
    }
    if (this.arquivos().some((jaNaLista) => jaNaLista.nome === arquivo.name)) {
      this.erro.set(`"${arquivo.name}" já está na lista.`);
      return;
    }

    this.erro.set(null);
    this.arquivos.set([
      ...this.arquivos(),
      {
        nome: arquivo.name,
        tamanhoBytes: arquivo.size,
        percentual: 0,
        id: null,
        erro: null,
        daVersao: null,
      },
    ]);

    this.submissoes.subirArquivo(this.etapaId, arquivo).subscribe({
      next: (progresso) => {
        this.atualizarNaLista(arquivo.name, {
          percentual: progresso.percentual,
          id: progresso.concluido?.id ?? null,
        });
      },
      error: (erro: unknown) => {
        this.atualizarNaLista(arquivo.name, {
          erro: mensagemDeErro(erro, 'Falha ao enviar.'),
        });
      },
    });
  }

  /** Troca so os campos informados de um arquivo da lista, preservando o resto. */
  private atualizarNaLista(nome: string, mudancas: Partial<ArquivoNaTela>): void {
    this.arquivos.set(
      this.arquivos().map((arquivo) => {
        if (arquivo.nome !== nome) {
          return arquivo;
        }
        return { ...arquivo, ...mudancas };
      }),
    );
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
        this.fase.set(resultado.fase);
        this.historico.set(resultado.historico);

        if (resultado.historico.length > 0) {
          this.versaoAtual.set(resultado.historico[0].numeroVersao);
          this.arquivos.set(arquivosDaUltimaEntrega(resultado.historico[0]));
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

/**
 * A lista de partida numa nova versao: os PDFs da entrega mais recente, ja prontos
 * (com id). E a versao mais recente, e nao o valor do momento: o aluno continua de
 * onde parou, mesmo que a ultima entrega ainda nao tenha parecer.
 */
export function arquivosDaUltimaEntrega(ultima: SubmissaoNoHistorico): ArquivoNaTela[] {
  const lista: ArquivoNaTela[] = [];
  for (const arquivo of ultima.arquivos) {
    lista.push({
      nome: arquivo.nomeOriginal,
      tamanhoBytes: arquivo.tamanhoBytes,
      percentual: 100,
      id: arquivo.id,
      erro: null,
      daVersao: ultima.numeroVersao,
    });
  }
  return lista;
}

function mensagemDeErro(erro: unknown, padrao: string): string {
  // O backend responde RFC 7807 (ProblemDetail): o campo `detail` traz a mensagem
  // de negocio, por exemplo a quantidade minima de arquivos da etapa.
  if (erro instanceof HttpErrorResponse && typeof erro.error?.detail === 'string') {
    return erro.error.detail;
  }
  if (erro instanceof HttpErrorResponse && erro.status === 413) {
    return 'O arquivo é grande demais para o servidor.';
  }
  return padrao;
}

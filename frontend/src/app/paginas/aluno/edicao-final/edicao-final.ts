import { HttpErrorResponse } from '@angular/common/http';
import { ChangeDetectionStrategy, Component, OnInit, WritableSignal, computed, inject, signal } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { forkJoin } from 'rxjs';

import { Aviso } from '../../../compartilhado/aviso/aviso';
import { Botao } from '../../../compartilhado/botao/botao';
import { CabecalhoTela } from '../../../compartilhado/cabecalho-tela/cabecalho-tela';
import { CampoTexto } from '../../../compartilhado/campo-texto/campo-texto';
import { Cartao } from '../../../compartilhado/cartao/cartao';
import { ConversaEtapa } from '../../../compartilhado/conversa-etapa/conversa-etapa';
import { DicasEtapa } from '../../../compartilhado/dicas-etapa/dicas-etapa';
import { EditorRico, ModoDoEditor } from '../../../compartilhado/editor-rico/editor-rico';
import { Icone } from '../../../compartilhado/icone/icone';
import { Modal } from '../../../compartilhado/modal/modal';
import { Stepper } from '../../../compartilhado/stepper/stepper';
import { ArtigoService } from '../../../nucleo/artigo-service';
import { AuthService } from '../../../nucleo/auth/auth-service';
import { JornadaService } from '../../../nucleo/jornada-service';
import {
  DetalheFase,
  EtapaNaFase,
  FormatoDaSecao,
  SecaoEdicaoFinal,
  SecaoGravadaDoArtigoFinal,
  SubmissaoNoHistorico,
} from '../../../nucleo/modelos';
import { SubmissaoService } from '../../../nucleo/submissao-service';
import { passosDaEtapa, rotuloDaProducao } from '../passos-da-fase';
import { MISSAO_HABILITADA } from '../../../nucleo/configuracao';
import { destinoVoltarParaFase, rotuloVoltarParaFase } from '../voltar-para-fase';

/**
 * Uma secao enquanto o aluno edita.
 *
 * `geracao` sobe a cada "Reimportar". A lista e desenhada com `track` na chave E na
 * geracao, entao reimportar recria o editor daquela secao com o texto novo. Sem isso o
 * editor nao trocaria de conteudo quando o texto reimportado fosse igual ao que ele
 * abriu: o signal de conteudoInicial nao muda, e o EditorRico so le o conteudo inicial
 * quando ele muda (ver o Javadoc de EditorRico).
 */
export interface SecaoEmEdicao {
  dados: SecaoEdicaoFinal;
  formato: FormatoDaSecao;
  /** O texto com que o editor abre. */
  conteudoInicial: string;
  /** O texto atual: Delta (JSON) em TEXTO_RICO, texto puro em TEXTO_CURTO. */
  valor: WritableSignal<string>;
  /** Caracteres escritos, emitidos pelo editor rico. Nao se deduz de valor(), que e JSON. */
  caracteresDoEditor: WritableSignal<number>;
  geracao: number;
}

/**
 * Edicao final do artigo: o artigo inteiro, uma secao por etapa de origem, cada uma no
 * proprio editor. RF86, JC0066, ADR-014.
 *
 * O texto de cada secao chega pronto do backend (GET /api/artigo/edicao-final): o da
 * ultima versao enviada do artigo final ou, na primeira vez, o valor do momento da etapa
 * de origem. A tela nao decide de onde vem nenhum texto (regra 4).
 *
 * Enviar cria uma versao nova SO desta etapa. As etapas de origem nao mudam e nenhuma
 * fase reabre (regras 1 e 3): o ajuste fica so no artigo final.
 */
@Component({
  selector: 'jc-edicao-final',
  imports: [
    Aviso,
    Botao,
    CabecalhoTela,
    CampoTexto,
    Cartao,
    ConversaEtapa,
    DicasEtapa,
    EditorRico,
    Icone,
    Modal,
    Stepper,
  ],
  templateUrl: './edicao-final.html',
  styleUrl: './edicao-final.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class EdicaoFinal implements OnInit {
  private readonly rota = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly auth = inject(AuthService);
  private readonly jornada = inject(JornadaService);
  private readonly submissoes = inject(SubmissaoService);
  private readonly artigo = inject(ArtigoService);

  private faseId = '';
  private etapaId = '';

  readonly nomeDoUsuario = computed(() => this.auth.usuario()?.nomeCompleto ?? null);
  readonly idDoUsuario = computed(() => this.auth.usuario()?.id ?? null);

  readonly etapa = signal<EtapaNaFase | null>(null);
  private readonly fase = signal<DetalheFase | null>(null);
  readonly ultimaVersao = signal<number | null>(null);
  readonly secoes = signal<SecaoEmEdicao[]>([]);

  /** Como vem do backend: da versao mais recente para a mais antiga. */
  readonly historico = signal<SubmissaoNoHistorico[]>([]);

  readonly carregando = signal(true);
  readonly enviando = signal(false);
  readonly erro = signal<string | null>(null);

  /** A secao cujo "Reimportar" espera confirmacao no modal. */
  readonly secaoParaReimportar = signal<SecaoEmEdicao | null>(null);

  readonly passos = computed(() =>
    passosDaEtapa(rotuloDaProducao(this.etapa()), this.etapa()?.estado ?? 'NAO_INICIADA', MISSAO_HABILITADA),
  );

  /** Mesma ordem cronologica da tela de escrita: termina no ultimo parecer. */
  readonly conversa = computed(() => {
    const cronologica: SubmissaoNoHistorico[] = [...this.historico()];
    cronologica.reverse();
    return cronologica;
  });

  readonly proximaVersao = computed(() => (this.ultimaVersao() ?? 0) + 1);

  /** Todas as secoes dentro dos limites da etapa de origem, o mesmo que o servidor confere. */
  readonly podeEnviar = computed(() => {
    const secoes = this.secoes();
    if (secoes.length === 0) {
      return false;
    }
    for (const secao of secoes) {
      if (this.foraDoLimite(secao)) {
        return false;
      }
    }
    return true;
  });

  readonly secoesForaDoLimite = computed(() => {
    const nomes: string[] = [];
    for (const secao of this.secoes()) {
      if (this.foraDoLimite(secao)) {
        nomes.push(secao.dados.titulo);
      }
    }
    return nomes;
  });

  readonly rotuloDoEnvio = computed(() => {
    if (this.ultimaVersao() === null) {
      return 'Enviar artigo final';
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

  ehTextoRico(secao: SecaoEmEdicao): boolean {
    return secao.formato === 'TEXTO_RICO';
  }

  /** O titulo usa a barra reduzida do editor, como na Fase 1. */
  modoDoEditor(secao: SecaoEmEdicao): ModoDoEditor {
    if (secao.dados.chave === 'titulo') {
      return 'titulo';
    }
    return 'academico';
  }

  /**
   * O que os limites contam: em TEXTO_RICO o texto extraido do Delta (emitido pelo
   * editor), em TEXTO_CURTO o proprio campo sem espacos nas pontas. E o mesmo criterio
   * do servidor (SubmissaoService.validarSecaoDoArtigoFinal).
   */
  quantidade(secao: SecaoEmEdicao): number {
    if (this.ehTextoRico(secao)) {
      return secao.caracteresDoEditor();
    }
    return secao.valor().trim().length;
  }

  foraDoLimite(secao: SecaoEmEdicao): boolean {
    const quantidade = this.quantidade(secao);
    if (quantidade === 0) {
      return true;
    }
    const minimo = secao.dados.tamanhoMinimo;
    const maximo = secao.dados.tamanhoMaximo;
    const abaixoDoMinimo = minimo !== null && quantidade < minimo;
    const acimaDoMaximo = maximo !== null && quantidade > maximo;
    return abaixoDoMinimo || acimaDoMaximo;
  }

  pedirReimportacao(secao: SecaoEmEdicao): void {
    this.secaoParaReimportar.set(secao);
  }

  cancelarReimportacao(): void {
    this.secaoParaReimportar.set(null);
  }

  /** Troca so a secao confirmada pelo valor atual da etapa de origem. */
  confirmarReimportacao(): void {
    const alvo = this.secaoParaReimportar();
    if (alvo === null) {
      return;
    }
    const reimportada = criarSecaoEmEdicao(
      alvo.dados,
      alvo.dados.formatoDeOrigem,
      alvo.dados.conteudoDeOrigem,
      alvo.geracao + 1,
    );
    const novas: SecaoEmEdicao[] = [];
    for (const secao of this.secoes()) {
      if (secao.dados.chave === alvo.dados.chave) {
        novas.push(reimportada);
      } else {
        novas.push(secao);
      }
    }
    this.secoes.set(novas);
    this.secaoParaReimportar.set(null);
  }

  enviar(): void {
    if (!this.podeEnviar()) {
      return;
    }
    this.enviando.set(true);
    this.erro.set(null);

    this.submissoes.submeter(this.etapaId, montarConteudoDoArtigoFinal(this.secoes())).subscribe({
      next: () => {
        this.enviando.set(false);
        this.jornada.recarregarTrilha();
        this.router.navigate(['/aluno/fases', this.faseId, 'etapas', this.etapaId, 'resultado']);
      },
      error: (erro: unknown) => {
        this.enviando.set(false);
        this.erro.set(mensagemDeErro(erro, 'Não foi possível enviar o artigo final. Tente novamente.'));
      },
    });
  }

  private carregar(): void {
    this.carregando.set(true);
    this.erro.set(null);

    forkJoin({
      fase: this.jornada.obterDetalheDaFase(this.faseId),
      rascunho: this.artigo.edicaoFinal(),
      historico: this.submissoes.listarHistorico(this.etapaId),
    }).subscribe({
      next: (resultado) => {
        const etapaDaRota = resultado.fase.etapas.find((candidata) => candidata.id === this.etapaId) ?? null;
        this.etapa.set(etapaDaRota);
        this.fase.set(resultado.fase);
        this.historico.set(resultado.historico);
        this.ultimaVersao.set(resultado.rascunho.ultimaVersao);

        const secoes: SecaoEmEdicao[] = [];
        for (const dados of resultado.rascunho.secoes) {
          secoes.push(criarSecaoEmEdicao(dados, dados.formato, dados.conteudo, 0));
        }
        this.secoes.set(secoes);
        this.carregando.set(false);
      },
      error: (erro: unknown) => {
        // 409 SECAO_OBRIGATORIA_AUSENTE: o detail ja diz qual etapa falta enviar.
        this.erro.set(mensagemDeErro(erro, 'Não foi possível montar o artigo final.'));
        this.carregando.set(false);
      },
    });
  }
}

export function criarSecaoEmEdicao(
  dados: SecaoEdicaoFinal,
  formato: FormatoDaSecao,
  conteudo: string,
  geracao: number,
): SecaoEmEdicao {
  return {
    dados,
    formato,
    conteudoInicial: conteudo,
    valor: signal(conteudo),
    caracteresDoEditor: signal(0),
    geracao,
  };
}

/**
 * O JSON que o servidor le em ConteudoArtigoFinal. Em TEXTO_RICO o valor ja e o JSON do
 * Delta, e trim() nele mexeria no JSON, nao no texto.
 */
export function montarConteudoDoArtigoFinal(secoes: SecaoEmEdicao[]): string {
  const gravadas: SecaoGravadaDoArtigoFinal[] = [];
  for (const secao of secoes) {
    let conteudo = secao.valor();
    if (secao.formato === 'TEXTO_CURTO') {
      conteudo = conteudo.trim();
    }
    gravadas.push({
      chave: secao.dados.chave,
      titulo: secao.dados.titulo,
      etapaOrigemId: secao.dados.etapaOrigemId,
      formato: secao.formato,
      conteudo,
    });
  }
  return JSON.stringify({ secoes: gravadas });
}

function mensagemDeErro(erro: unknown, padrao: string): string {
  if (erro instanceof HttpErrorResponse && typeof erro.error?.detail === 'string') {
    return erro.error.detail;
  }
  return padrao;
}

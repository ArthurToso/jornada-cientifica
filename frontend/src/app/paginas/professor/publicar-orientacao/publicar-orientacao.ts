import { HttpErrorResponse } from '@angular/common/http';
import { ChangeDetectionStrategy, Component, OnInit, computed, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';

import { Botao } from '../../../compartilhado/botao/botao';
import { CampoTexto } from '../../../compartilhado/campo-texto/campo-texto';
import { Cartao } from '../../../compartilhado/cartao/cartao';
import { ArquivoService } from '../../../nucleo/arquivo-service';
import { Arquivo, FaseParaProfessor } from '../../../nucleo/modelos';
import { OrientacaoService } from '../../../nucleo/orientacao-service';
import { Icone } from '../../../compartilhado/icone/icone';
import { Aviso } from '../../../compartilhado/aviso/aviso';
import { Modal } from '../../../compartilhado/modal/modal';
import { ItemAnexo, tamanhoLegivel } from '../../../compartilhado/item-anexo/item-anexo';
import { CabecalhoTela } from '../../../compartilhado/cabecalho-tela/cabecalho-tela';

/** 15 MB: o mesmo limite de spring.servlet.multipart.max-file-size no backend. */
const TAMANHO_MAXIMO_BYTES = 15 * 1024 * 1024;

/**
 * Publicacao da orientacao de uma fase: texto e anexos. RF10, RF13.
 *
 * Texto e anexos sao salvos separadamente, em chamadas distintas, porque o servidor
 * tambem os trata separadamente desde a migration V8. Isso e o que permite acrescentar
 * um anexo sem reescrever o texto, e excluir um anexo sem mexer nos outros.
 *
 * A orientacao NAO segue a regra de imutabilidade das submissoes: ela e material do
 * professor, nao producao avaliada do aluno. Republicar reescreve no lugar, sem versao
 * anterior — por isso a tela avisa que a alteracao e definitiva.
 */
@Component({
  selector: 'jc-publicar-orientacao',
  imports: [Cartao, Botao, CampoTexto, DatePipe, Icone, Aviso, Modal, ItemAnexo, CabecalhoTela],
  templateUrl: './publicar-orientacao.html',
  styleUrl: './publicar-orientacao.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class PublicarOrientacao implements OnInit {
  private readonly orientacoes = inject(OrientacaoService);
  private readonly arquivos = inject(ArquivoService);

  readonly fases = signal<FaseParaProfessor[]>([]);
  readonly faseSelecionadaId = signal<string | null>(null);

  readonly texto = signal('');
  readonly arquivosEscolhidos = signal<File[]>([]);

  readonly carregando = signal(true);
  readonly salvandoTexto = signal(false);
  readonly enviandoAnexos = signal(false);
  readonly baixandoId = signal<string | null>(null);
  readonly excluindoId = signal<string | null>(null);

  readonly erro = signal<string | null>(null);
  readonly sucesso = signal<string | null>(null);

  /** Anexo que o professor pediu para excluir e ainda nao confirmou. */
  readonly anexoParaExcluir = signal<Arquivo | null>(null);

  readonly faseSelecionada = computed<FaseParaProfessor | null>(() => {
    const id = this.faseSelecionadaId();
    if (id === null) {
      return null;
    }
    return this.fases().find((fase) => fase.id === id) ?? null;
  });

  readonly anexos = computed<Arquivo[]>(() => this.faseSelecionada()?.anexos ?? []);

  readonly jaPublicada = computed(() => this.faseSelecionada()?.orientacaoTexto !== null);

  readonly podeSalvarTexto = computed(() => this.texto().trim().length > 0);

  readonly rotuloDoBotaoDeTexto = computed(() => {
    if (this.jaPublicada()) {
      return 'Salvar texto';
    }
    return 'Publicar orientação';
  });

  ngOnInit(): void {
    this.carregar();
  }

  selecionarFase(faseId: string): void {
    this.faseSelecionadaId.set(faseId);
    this.arquivosEscolhidos.set([]);
    this.erro.set(null);
    this.sucesso.set(null);
    this.texto.set(this.faseSelecionada()?.orientacaoTexto ?? '');
  }

  // --- texto -------------------------------------------------------------

  salvarTexto(): void {
    const fase = this.faseSelecionada();
    if (fase === null || !this.podeSalvarTexto()) {
      return;
    }

    this.salvandoTexto.set(true);
    this.erro.set(null);
    this.sucesso.set(null);

    this.orientacoes.publicarTexto(fase.id, this.texto().trim()).subscribe({
      next: () => {
        this.salvandoTexto.set(false);
        this.sucesso.set(`Texto da Fase ${fase.ordem} publicado. Os alunos já veem a alteração.`);
        this.carregar();
      },
      error: (erro: unknown) => {
        this.salvandoTexto.set(false);
        this.erro.set(mensagemDeErro(erro, 'Não foi possível salvar o texto.'));
      },
    });
  }

  // --- anexos ------------------------------------------------------------

  aoEscolherArquivos(evento: Event): void {
    const campo = evento.target as HTMLInputElement;
    const escolhidos = Array.from(campo.files ?? []);

    const grandeDemais = escolhidos.find((arquivo) => arquivo.size > TAMANHO_MAXIMO_BYTES);
    if (grandeDemais !== undefined) {
      this.erro.set(`"${grandeDemais.name}" passa de 15 MB, o limite aceito pelo servidor.`);
      campo.value = '';
      this.arquivosEscolhidos.set([]);
      return;
    }

    this.erro.set(null);
    this.arquivosEscolhidos.set(escolhidos);
  }

  enviarAnexos(campoArquivo: HTMLInputElement): void {
    const fase = this.faseSelecionada();
    const escolhidos = this.arquivosEscolhidos();
    if (fase === null || escolhidos.length === 0) {
      return;
    }

    this.enviandoAnexos.set(true);
    this.erro.set(null);
    this.sucesso.set(null);

    this.orientacoes.anexar(fase.id, escolhidos).subscribe({
      next: (anexosAtualizados) => {
        this.enviandoAnexos.set(false);
        this.arquivosEscolhidos.set([]);
        // Limpar o input e obrigatorio: sem isso o navegador segue mostrando os
        // nomes antigos e escolher o mesmo arquivo de novo nao dispara o evento.
        campoArquivo.value = '';
        this.sucesso.set(
          escolhidos.length === 1
            ? 'Anexo adicionado.'
            : `${escolhidos.length} anexos adicionados.`,
        );
        this.atualizarAnexosDaFaseSelecionada(anexosAtualizados);
      },
      error: (erro: unknown) => {
        this.enviandoAnexos.set(false);
        this.erro.set(mensagemDeErro(erro, 'Não foi possível enviar os anexos.'));
      },
    });
  }

  descartarEscolha(campoArquivo: HTMLInputElement): void {
    this.arquivosEscolhidos.set([]);
    campoArquivo.value = '';
  }

  baixar(anexo: Arquivo): void {
    this.baixandoId.set(anexo.id);
    this.arquivos.baixar(anexo.id, anexo.nomeOriginal).subscribe({
      next: () => this.baixandoId.set(null),
      error: () => {
        this.baixandoId.set(null);
        this.erro.set(`Não foi possível baixar "${anexo.nomeOriginal}".`);
      },
    });
  }

  /**
   * Excluir apaga o arquivo de vez — metadado e conteudo no disco. Nao ha lixeira,
   * entao a confirmacao existe para o clique errado nao custar o material.
   */
  pedirConfirmacaoDeExclusao(anexo: Arquivo): void {
    this.anexoParaExcluir.set(anexo);
  }

  cancelarExclusao(): void {
    this.anexoParaExcluir.set(null);
  }

  confirmarExclusao(): void {
    const fase = this.faseSelecionada();
    const anexo = this.anexoParaExcluir();
    if (fase === null || anexo === null) {
      return;
    }

    this.anexoParaExcluir.set(null);
    this.excluindoId.set(anexo.id);
    this.erro.set(null);
    this.sucesso.set(null);

    this.orientacoes.excluirAnexo(fase.id, anexo.id).subscribe({
      next: () => {
        this.excluindoId.set(null);
        this.sucesso.set(`"${anexo.nomeOriginal}" foi excluído.`);
        const restantes = this.anexos().filter((candidato) => candidato.id !== anexo.id);
        this.atualizarAnexosDaFaseSelecionada(restantes);
      },
      error: (erro: unknown) => {
        this.excluindoId.set(null);
        this.erro.set(mensagemDeErro(erro, 'Não foi possível excluir o anexo.'));
      },
    });
  }

  // --- apoio -------------------------------------------------------------

  /** A lista de escolhidos (antes do envio) mostra o tamanho como os anexos. */
  readonly tamanhoLegivel = tamanhoLegivel;

  /**
   * Troca a lista de anexos da fase aberta sem refazer GET /professor/fases.
   * O servidor ja devolveu a lista atualizada; recarregar tudo so piscaria a tela.
   */
  private atualizarAnexosDaFaseSelecionada(anexos: Arquivo[]): void {
    const id = this.faseSelecionadaId();
    this.fases.set(
      this.fases().map((fase) => {
        if (fase.id !== id) {
          return fase;
        }
        return { ...fase, anexos };
      }),
    );
  }

  private carregar(): void {
    this.carregando.set(true);

    this.orientacoes.listarFases().subscribe({
      next: (fases) => {
        this.fases.set(fases);

        // Primeira carga: abre na Fase 1, a unica com conteudo cadastrado hoje.
        if (this.faseSelecionadaId() === null && fases.length > 0) {
          this.faseSelecionadaId.set(fases[0].id);
          this.texto.set(fases[0].orientacaoTexto ?? '');
        }

        this.carregando.set(false);
      },
      error: () => {
        this.erro.set('Não foi possível carregar as fases.');
        this.carregando.set(false);
      },
    });
  }
}

function mensagemDeErro(erro: unknown, padrao: string): string {
  if (erro instanceof HttpErrorResponse && typeof erro.error?.detail === 'string') {
    return erro.error.detail;
  }
  if (erro instanceof HttpErrorResponse && erro.status === 413) {
    return 'O arquivo é grande demais para o servidor.';
  }
  return padrao;
}

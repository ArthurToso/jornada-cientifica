import { HttpErrorResponse } from '@angular/common/http';
import { ChangeDetectionStrategy, Component, OnInit, computed, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';

import { Botao } from '../../../compartilhado/botao/botao';
import { CampoTexto } from '../../../compartilhado/campo-texto/campo-texto';
import { Cartao } from '../../../compartilhado/cartao/cartao';
import { ArquivoService } from '../../../nucleo/arquivo-service';
import { FaseParaProfessor } from '../../../nucleo/modelos';
import { OrientacaoService } from '../../../nucleo/orientacao-service';

/** 15 MB: o mesmo limite de spring.servlet.multipart.max-file-size no backend. */
const TAMANHO_MAXIMO_BYTES = 15 * 1024 * 1024;

/**
 * Publicacao da orientacao de uma fase: texto + anexo opcional. RF10, RF13.
 *
 * A orientacao NAO segue a regra de imutabilidade das submissoes: ela e material
 * do professor, nao producao avaliada do aluno. Republicar revisa o texto no lugar,
 * sem criar versao — e por isso que a tela avisa que a alteracao e definitiva.
 */
@Component({
  selector: 'jc-publicar-orientacao',
  imports: [Cartao, Botao, CampoTexto, DatePipe],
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
  readonly novoAnexo = signal<File | null>(null);

  readonly carregando = signal(true);
  readonly publicando = signal(false);
  readonly baixandoAnexo = signal(false);
  readonly erro = signal<string | null>(null);
  readonly sucesso = signal<string | null>(null);

  readonly faseSelecionada = computed<FaseParaProfessor | null>(() => {
    const id = this.faseSelecionadaId();
    if (id === null) {
      return null;
    }
    return this.fases().find((fase) => fase.id === id) ?? null;
  });

  readonly jaPublicada = computed(() => this.faseSelecionada()?.orientacaoTexto !== null);

  readonly podePublicar = computed(() => this.texto().trim().length > 0);

  readonly rotuloDoBotao = computed(() => {
    if (this.jaPublicada()) {
      return 'Salvar alterações';
    }
    return 'Publicar orientação';
  });

  ngOnInit(): void {
    this.carregar();
  }

  selecionarFase(faseId: string): void {
    this.faseSelecionadaId.set(faseId);
    this.novoAnexo.set(null);
    this.erro.set(null);
    this.sucesso.set(null);
    this.texto.set(this.faseSelecionada()?.orientacaoTexto ?? '');
  }

  aoEscolherArquivo(evento: Event): void {
    const campo = evento.target as HTMLInputElement;
    const arquivo = campo.files?.[0] ?? null;

    if (arquivo !== null && arquivo.size > TAMANHO_MAXIMO_BYTES) {
      this.erro.set('O anexo passa de 15 MB, o limite aceito pelo servidor.');
      campo.value = '';
      this.novoAnexo.set(null);
      return;
    }

    this.erro.set(null);
    this.novoAnexo.set(arquivo);
  }

  removerAnexoEscolhido(): void {
    this.novoAnexo.set(null);
  }

  baixarAnexoAtual(): void {
    const anexo = this.faseSelecionada()?.anexo;
    if (anexo === null || anexo === undefined) {
      return;
    }
    this.baixandoAnexo.set(true);
    this.arquivos.baixar(anexo.id, anexo.nomeOriginal).subscribe({
      next: () => this.baixandoAnexo.set(false),
      error: () => {
        this.baixandoAnexo.set(false);
        this.erro.set('Não foi possível baixar o anexo.');
      },
    });
  }

  publicar(): void {
    const fase = this.faseSelecionada();
    if (fase === null || !this.podePublicar()) {
      return;
    }

    this.publicando.set(true);
    this.erro.set(null);
    this.sucesso.set(null);

    this.orientacoes.publicar(fase.id, this.texto().trim(), this.novoAnexo()).subscribe({
      next: () => {
        this.publicando.set(false);
        this.novoAnexo.set(null);
        this.sucesso.set(`Orientação da Fase ${fase.ordem} publicada. Os alunos já veem o texto.`);
        // Recarrega para a tela passar a mostrar o anexo recem-enviado e a data
        // de atualizacao que o servidor gravou.
        this.carregar();
      },
      error: (erro: unknown) => {
        this.publicando.set(false);
        this.erro.set(mensagemDeErro(erro));
      },
    });
  }

  tamanhoLegivel(bytes: number): string {
    const kilobytes = bytes / 1024;
    if (kilobytes < 1024) {
      return `${kilobytes.toFixed(0)} KB`;
    }
    return `${(kilobytes / 1024).toFixed(1)} MB`;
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

function mensagemDeErro(erro: unknown): string {
  if (erro instanceof HttpErrorResponse && typeof erro.error?.detail === 'string') {
    return erro.error.detail;
  }
  if (erro instanceof HttpErrorResponse && erro.status === 413) {
    return 'O anexo é grande demais para o servidor.';
  }
  return 'Não foi possível publicar a orientação. Tente novamente.';
}

import { DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { ChangeDetectionStrategy, Component, ElementRef, OnDestroy, OnInit, computed, inject, signal, viewChild } from '@angular/core';
import { Observable } from 'rxjs';

import { Aviso } from '../../compartilhado/aviso/aviso';
import { Botao } from '../../compartilhado/botao/botao';
import { CabecalhoTela } from '../../compartilhado/cabecalho-tela/cabecalho-tela';
import { Cartao } from '../../compartilhado/cartao/cartao';
import { Icone } from '../../compartilhado/icone/icone';
import { Modal } from '../../compartilhado/modal/modal';
import { AuthService } from '../../nucleo/auth/auth-service';
import { BibliotecaService } from '../../nucleo/biblioteca-service';
import { EstatisticasBiblioteca, MaterialBiblioteca, OpcoesBiblioteca } from '../../nucleo/modelos';

/** Catálogo do aluno e gestão dos materiais publicados pelo professor. RF37–RF41, RF50–RF56. */
@Component({
  selector: 'jc-biblioteca',
  imports: [Aviso, Botao, CabecalhoTela, Cartao, DatePipe, Icone, Modal],
  templateUrl: './biblioteca.html',
  styleUrl: './biblioteca.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class Biblioteca implements OnInit, OnDestroy {
  /** 50 MB: limite do multipart em application.yml (RNF06). */
  private readonly tamanhoMaximo = 50 * 1024 * 1024;
  private buscaAtual = 0;
  private readonly api = inject(BibliotecaService);
  private readonly auth = inject(AuthService);
  private readonly campoArquivo = viewChild<ElementRef<HTMLInputElement>>('campoArquivo');

  readonly ehProfessor = computed(() => this.auth.papel() === 'PROFESSOR');
  readonly opcoes = signal<OpcoesBiblioteca>({ fases: [], categorias: [] });
  readonly materiais = signal<MaterialBiblioteca[]>([]);
  readonly recomendados = signal<MaterialBiblioteca[]>([]);
  readonly estatisticas = signal<EstatisticasBiblioteca | null>(null);
  readonly carregando = signal(true);
  readonly salvando = signal(false);
  readonly ocupadoId = signal<string | null>(null);
  readonly erro = signal<string | null>(null);
  readonly sucesso = signal<string | null>(null);

  readonly termo = signal('');
  readonly faseFiltro = signal('');
  readonly categoriaFiltro = signal('');

  readonly editandoId = signal<string | null>(null);
  readonly titulo = signal('');
  readonly descricao = signal('');
  readonly faseFormulario = signal('');
  readonly categoriaFormulario = signal('');
  readonly arquivoNovo = signal<File | null>(null);
  readonly paraExcluir = signal<MaterialBiblioteca | null>(null);
  readonly videoUrl = signal<string | null>(null);
  readonly videoTitulo = signal('');

  acessosDoMaterial(id: string): { visualizacoes: number; downloads: number } | null {
    return this.estatisticas()?.materiais.find((material) => material.materialId === id) ?? null;
  }

  ngOnInit(): void {
    this.carregarOpcoes();
    if (this.ehProfessor()) {
      this.carregarDoProfessor();
    } else {
      this.buscar();
      this.api.recomendados().subscribe({
        next: (itens) => this.recomendados.set(itens),
        error: (erro: unknown) => this.erro.set(mensagemDeErro(erro, 'Não foi possível carregar as recomendações.')),
      });
    }
  }

  ngOnDestroy(): void {
    this.fecharVideo();
  }

  private carregarOpcoes(): void {
    this.api.opcoes().subscribe({
      next: (opcoes) => this.opcoes.set(opcoes),
      error: (erro: unknown) => this.erro.set(mensagemDeErro(erro, 'Não foi possível carregar os filtros.')),
    });
  }

  buscar(): void {
    const busca = ++this.buscaAtual;
    this.carregando.set(true);
    this.api.buscar(this.termo(), this.faseFiltro(), this.categoriaFiltro()).subscribe({
      next: (itens) => {
        if (busca !== this.buscaAtual) return;
        this.materiais.set(itens);
        this.carregando.set(false);
      },
      error: (erro: unknown) => {
        if (busca !== this.buscaAtual) return;
        this.carregando.set(false);
        this.erro.set(mensagemDeErro(erro, 'Não foi possível carregar o catálogo.'));
      },
    });
  }

  private carregarDoProfessor(): void {
    this.carregando.set(true);
    this.api.meusMateriais().subscribe({
      next: (itens) => {
        this.materiais.set(itens);
        this.carregando.set(false);
      },
      error: (erro: unknown) => {
        this.carregando.set(false);
        this.erro.set(mensagemDeErro(erro, 'Não foi possível carregar seus materiais.'));
      },
    });
    this.api.estatisticas().subscribe({
      next: (dados) => this.estatisticas.set(dados),
      error: (erro: unknown) => this.erro.set(mensagemDeErro(erro, 'Não foi possível carregar as estatísticas.')),
    });
  }

  nomeDaFase(id: string | null): string {
    if (id === null) return 'Todas as fases';
    return this.opcoes().fases.find((fase) => fase.id === id)?.nome ?? 'Fase';
  }

  ehVideo(material: MaterialBiblioteca): boolean {
    return ['video/mp4', 'video/webm', 'video/ogg'].includes(material.arquivo.tipoConteudo.toLowerCase());
  }

  aoEscolherArquivo(evento: Event): void {
    const campo = evento.target as HTMLInputElement;
    const arquivo = campo.files?.[0] ?? null;
    if (arquivo !== null && arquivo.size > this.tamanhoMaximo) {
      this.arquivoNovo.set(null);
      this.erro.set('O arquivo passa de 50 MB, o limite aceito pelo servidor.');
      campo.value = '';
      return;
    }
    this.erro.set(null);
    this.arquivoNovo.set(arquivo);
  }

  editar(material: MaterialBiblioteca): void {
    this.editandoId.set(material.id);
    this.titulo.set(material.titulo);
    this.descricao.set(material.descricao);
    this.faseFormulario.set(material.faseId ?? '');
    this.categoriaFormulario.set(material.categoria ?? '');
    this.arquivoNovo.set(null);
    this.erro.set(null);
  }

  cancelarEdicao(): void {
    this.editandoId.set(null);
    this.titulo.set('');
    this.descricao.set('');
    this.faseFormulario.set('');
    this.categoriaFormulario.set('');
    this.arquivoNovo.set(null);
  }

  salvar(): void {
    const titulo = this.titulo().trim();
    const descricao = this.descricao().trim();
    const id = this.editandoId();
    const arquivo = this.arquivoNovo();
    if (!titulo || !descricao || (id === null && arquivo === null)) {
      this.erro.set('Informe título, descrição e um arquivo para publicar.');
      return;
    }
    this.salvando.set(true);
    this.erro.set(null);
    let operacao: Observable<MaterialBiblioteca>;
    if (id === null && arquivo !== null) {
      operacao = this.api.publicar(arquivo, titulo, descricao, this.faseFormulario(), this.categoriaFormulario());
    } else if (id !== null) {
      operacao = this.api.editar(id, titulo, descricao, this.faseFormulario(), this.categoriaFormulario());
    } else {
      return;
    }
    operacao.subscribe({
      next: () => {
        this.salvando.set(false);
        this.sucesso.set(id === null ? 'Material publicado.' : 'Material atualizado.');
        this.cancelarEdicao();
        const campo = this.campoArquivo();
        if (campo !== undefined) campo.nativeElement.value = '';
        this.carregarDoProfessor();
        this.carregarOpcoes();
      },
      error: (erro: unknown) => {
        this.salvando.set(false);
        this.erro.set(mensagemDeErro(erro, 'Não foi possível salvar o material.'));
      },
    });
  }

  alterarVisibilidade(material: MaterialBiblioteca): void {
    this.executarNoMaterial(material.id, this.api.alterarVisibilidade(material.id, !material.visivel),
      material.visivel ? 'Material ocultado.' : 'Material visível para os alunos.');
  }

  substituirArquivo(material: MaterialBiblioteca, evento: Event): void {
    const campo = evento.target as HTMLInputElement;
    const arquivo = campo.files?.[0];
    if (!arquivo) return;
    if (arquivo.size > this.tamanhoMaximo) {
      this.erro.set('O arquivo passa de 50 MB, o limite aceito pelo servidor.');
      campo.value = '';
      return;
    }
    this.executarNoMaterial(material.id, this.api.substituirArquivo(material.id, arquivo), 'Arquivo substituído.');
    campo.value = '';
  }

  excluir(): void {
    const material = this.paraExcluir();
    if (material === null) return;
    this.paraExcluir.set(null);
    this.executarNoMaterial(material.id, this.api.remover(material.id), 'Material excluído.');
  }

  private executarNoMaterial(id: string, operacao: Observable<unknown>, mensagem: string): void {
    this.ocupadoId.set(id);
    this.erro.set(null);
    operacao.subscribe({
      next: () => {
        this.ocupadoId.set(null);
        this.sucesso.set(mensagem);
        this.carregarDoProfessor();
        this.carregarOpcoes();
      },
      error: (erro: unknown) => {
        this.ocupadoId.set(null);
        this.erro.set(mensagemDeErro(erro, 'Não foi possível alterar o material.'));
      },
    });
  }

  baixar(material: MaterialBiblioteca): void {
    this.ocupadoId.set(material.id);
    this.api.baixar(material.id).subscribe({
      next: (conteudo) => {
        const url = URL.createObjectURL(conteudo);
        const link = document.createElement('a');
        link.href = url;
        link.download = material.arquivo.nomeOriginal;
        link.click();
        window.setTimeout(() => URL.revokeObjectURL(url), 60_000);
        this.ocupadoId.set(null);
      },
      error: (erro: unknown) => {
        this.ocupadoId.set(null);
        this.erro.set(mensagemDeErro(erro, 'Não foi possível baixar o arquivo.'));
      },
    });
  }

  assistir(material: MaterialBiblioteca): void {
    this.ocupadoId.set(material.id);
    this.api.reproduzir(material.id).subscribe({
      next: (conteudo) => {
        this.fecharVideo();
        this.videoUrl.set(URL.createObjectURL(conteudo));
        this.videoTitulo.set(material.titulo);
        this.ocupadoId.set(null);
      },
      error: (erro: unknown) => {
        this.ocupadoId.set(null);
        this.erro.set(mensagemDeErro(erro, 'Não foi possível reproduzir o vídeo.'));
      },
    });
  }

  fecharVideo(): void {
    const url = this.videoUrl();
    if (url !== null) URL.revokeObjectURL(url);
    this.videoUrl.set(null);
  }
}

function mensagemDeErro(erro: unknown, padrao: string): string {
  if (erro instanceof HttpErrorResponse && typeof erro.error?.detail === 'string') {
    return erro.error.detail;
  }
  if (erro instanceof HttpErrorResponse && erro.status === 413) {
    return 'O arquivo passa de 50 MB, o limite aceito pelo servidor.';
  }
  return padrao;
}

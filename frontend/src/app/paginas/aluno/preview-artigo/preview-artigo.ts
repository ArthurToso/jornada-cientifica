import { CommonModule } from '@angular/common';
import { ChangeDetectionStrategy, Component, inject, OnDestroy, signal } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { ArtigoService } from '../../../nucleo/artigo-service';
import { ArtigoPreview, SecaoPreview } from '../../../nucleo/modelos';

@Component({
  selector: 'jc-preview-artigo',
  imports: [CommonModule],
  templateUrl: './preview-artigo.html',
  styleUrl: './preview-artigo.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class PreviewArtigo implements OnDestroy {
  private readonly rota = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly artigoService = inject(ArtigoService);

  readonly preview = signal<ArtigoPreview | null>(null);
  readonly carregando = signal(true);
  readonly erro = signal<string | null>(null);
  readonly fase = signal(5);
  readonly voltarPara = signal<string | null>(null);
  readonly figuras = signal<Record<string, string>>({});
  readonly figurasComErro = signal<Set<string>>(new Set());
  readonly modoLeitura = signal<'rolagem' | 'pagina'>('rolagem');
  readonly paginaAtual = signal(0);
  readonly zoom = signal(100);
  private readonly urlsTemporarias = new Set<string>();

  constructor() {
    this.rota.queryParamMap.subscribe((parametros) => {
      const fase = Number(parametros.get('fase') ?? '5');
      this.fase.set(Number.isInteger(fase) && fase >= 1 && fase <= 5 ? fase : 5);
      this.voltarPara.set(parametros.get('voltar'));
      this.carregar();
    });
  }

  voltar(): void {
    const faseId = this.voltarPara();
    if (faseId === null) {
      this.router.navigate(['/aluno/dashboard']);
      return;
    }
    this.router.navigate(['/aluno/fases', faseId]);
  }

  ngOnDestroy(): void {
    for (const url of this.urlsTemporarias) {
      URL.revokeObjectURL(url);
    }
  }

  titulo(): string {
    return this.preview()?.secoes.find((secao) => secao.chave === 'titulo')?.conteudo
      ?? 'Título ainda não submetido';
  }

  secoesDeConteudo(): SecaoPreview[] {
    return this.preview()?.secoes.filter((secao) => secao.chave !== 'titulo') ?? [];
  }

  paginasDoArtigo(): SecaoPreview[][] {
    const secoes = this.secoesDeConteudo().flatMap((secao) => this.dividirSecaoLonga(secao));
    const paginas: SecaoPreview[][] = [];
    let pagina: SecaoPreview[] = [];
    let caracteres = 0;
    for (const secao of secoes) {
      const tamanho = this.textoDaSecao(secao).length + secao.figuras.length * 1400;
      if (pagina.length > 0 && caracteres + tamanho > 4200) {
        paginas.push(pagina);
        pagina = [];
        caracteres = 0;
      }
      pagina.push(secao);
      caracteres += tamanho;
    }
    if (pagina.length > 0) paginas.push(pagina);
    return paginas.length > 0 ? paginas : [[]];
  }

  private dividirSecaoLonga(secao: SecaoPreview): SecaoPreview[] {
    const texto = this.textoDaSecao(secao);
    if (texto.length <= 1200) return [secao];

    let blocos: string[];
    if (secao.formato === 'TEXTO_RICO') {
      try {
        const delta = JSON.parse(secao.conteudo) as { ops?: Array<{ insert?: unknown; attributes?: Record<string, unknown> }> };
        blocos = this.dividirOperacoesRicas(delta.ops ?? []);
      } catch {
        blocos = this.dividirTexto(texto);
      }
    } else {
      blocos = this.dividirTexto(texto);
    }

    return blocos.map((conteudo, indice) => ({
      ...secao,
      titulo: indice === 0 ? secao.titulo : '',
      conteudo,
      figuras: indice === blocos.length - 1 ? secao.figuras : [],
    }));
  }

  private dividirTexto(texto: string): string[] {
    const palavras = texto.match(/[^\s]+(?:\s+|$)/g) ?? [];
    const blocos: string[] = [];
    let bloco = '';
    for (const palavra of palavras) {
      if (bloco && bloco.length + palavra.length > 1200) {
        blocos.push(bloco.trimEnd());
        bloco = '';
      }
      bloco += palavra;
    }
    if (bloco.trim()) blocos.push(bloco.trimEnd());
    return blocos;
  }

  private dividirOperacoesRicas(
    operacoes: Array<{ insert?: unknown; attributes?: Record<string, unknown> }>,
  ): string[] {
    const blocos: string[] = [];
    let bloco: Array<{ insert: string; attributes?: Record<string, unknown> }> = [];
    let caracteres = 0;
    for (const operacao of operacoes) {
      if (typeof operacao.insert !== 'string') continue;
      const palavras = operacao.insert.match(/[^\s]+(?:\s+|$)/g) ?? [];
      for (const palavra of palavras) {
        if (caracteres > 0 && caracteres + palavra.length > 1200) {
          blocos.push(JSON.stringify({ ops: bloco }));
          bloco = [];
          caracteres = 0;
        }
        const ultima = bloco[bloco.length - 1];
        if (ultima && JSON.stringify(ultima.attributes ?? {}) === JSON.stringify(operacao.attributes ?? {})) {
          ultima.insert += palavra;
        } else {
          bloco.push({ insert: palavra, attributes: operacao.attributes });
        }
        caracteres += palavra.length;
      }
    }
    if (bloco.length > 0) blocos.push(JSON.stringify({ ops: bloco }));
    return blocos;
  }

  private textoDaSecao(secao: SecaoPreview): string {
    if (secao.formato !== 'TEXTO_RICO') return secao.conteudo;
    try {
      const delta = JSON.parse(secao.conteudo) as { ops?: Array<{ insert?: unknown }> };
      return (delta.ops ?? [])
        .map((operacao) => typeof operacao.insert === 'string' ? operacao.insert : '')
        .join('');
    } catch {
      return secao.conteudo;
    }
  }

  alternarModo(modo: 'rolagem' | 'pagina'): void {
    this.modoLeitura.set(modo);
    this.paginaAtual.set(0);
  }

  paginaAnterior(): void {
    this.paginaAtual.update((pagina) => Math.max(0, pagina - 1));
  }

  paginaSeguinte(): void {
    this.paginaAtual.update((pagina) => Math.min(this.paginasDoArtigo().length - 1, pagina + 1));
  }

  escalaZoom(): number {
    return this.zoom() / 100;
  }

  larguraFolha(): number {
    return 794 * this.escalaZoom();
  }

  alturaFolha(): number {
    return 1123 * this.escalaZoom();
  }

  reduzirZoom(): void {
    this.zoom.update((valor) => Math.max(75, valor - 10));
  }

  aumentarZoom(): void {
    this.zoom.update((valor) => Math.min(150, valor + 10));
  }

  conteudoSemTitulo(conteudo: string, titulo: string): string {
    const linhas = conteudo.split(/\r?\n/);
    return linhas[0]?.trim().toLocaleLowerCase() === titulo.trim().toLocaleLowerCase()
      ? linhas.slice(1).join('\n').trimStart()
      : conteudo;
  }

  conteudoRico(conteudo: string, titulo: string): string {
    try {
      const delta = JSON.parse(conteudo) as { ops?: Array<{ insert?: unknown; attributes?: Record<string, unknown> }> };
      const html = this.deltaParaHtml(delta.ops ?? []);
      const tituloEscapado = this.escapar(titulo).replace(/[.*+?^${}()|[\]\\]/g, '\\$&');
      return html.replace(new RegExp(`^<p>${tituloEscapado}</p>(?:<p>&nbsp;</p>)?`), '');
    } catch {
      return `<p>${this.escapar(this.conteudoSemTitulo(conteudo, titulo))}</p>`;
    }
  }

  urlDaFigura(arquivoId: string): string {
    return this.figuras()[arquivoId] ?? '';
  }

  private carregar(): void {
    this.carregando.set(true);
    this.erro.set(null);
    this.liberarFiguras();
    this.artigoService.preview(this.fase()).subscribe({
      next: (preview) => {
        this.preview.set(preview);
        this.paginaAtual.set(0);
        this.carregarFiguras(preview);
        this.carregando.set(false);
      },
      error: () => {
        this.erro.set('Não foi possível carregar o preview desta fase.');
        this.carregando.set(false);
      },
    });
  }

  private carregarFiguras(preview: ArtigoPreview): void {
    for (const secao of preview.secoes) {
      for (const figura of secao.figuras) {
        this.artigoService.figura(figura.arquivoId).subscribe({
          next: (conteudo) => {
            const url = URL.createObjectURL(conteudo);
            this.urlsTemporarias.add(url);
            this.figuras.update((atuais) => ({ ...atuais, [figura.arquivoId]: url }));
          },
          error: () => {
            this.figurasComErro.update((atuais) => new Set(atuais).add(figura.arquivoId));
          },
        });
      }
    }
  }

  private liberarFiguras(): void {
    for (const url of this.urlsTemporarias) {
      URL.revokeObjectURL(url);
    }
    this.urlsTemporarias.clear();
    this.figuras.set({});
    this.figurasComErro.set(new Set());
  }

  private deltaParaHtml(ops: Array<{ insert?: unknown; attributes?: Record<string, unknown> }>): string {
    let html = '';
    let linha = '';
    for (const operacao of ops) {
      if (typeof operacao.insert !== 'string') {
        continue;
      }
      const partes = operacao.insert.split('\n');
      for (let indice = 0; indice < partes.length; indice += 1) {
        linha += this.formatarTrecho(partes[indice], operacao.attributes ?? {});
        if (indice < partes.length - 1) {
          html += `<p>${linha || '&nbsp;'}</p>`;
          linha = '';
        }
      }
    }
    return html + (linha ? `<p>${linha}</p>` : '');
  }

  private formatarTrecho(texto: string, atributos: Record<string, unknown>): string {
    let resultado = this.escapar(texto);
    if (atributos['bold'] === true) resultado = `<strong>${resultado}</strong>`;
    if (atributos['italic'] === true) resultado = `<em>${resultado}</em>`;
    if (atributos['underline'] === true) resultado = `<u>${resultado}</u>`;
    return resultado;
  }

  private escapar(texto: string): string {
    return texto
      .replaceAll('&', '&amp;')
      .replaceAll('<', '&lt;')
      .replaceAll('>', '&gt;')
      .replaceAll('"', '&quot;')
      .replaceAll("'", '&#039;');
  }
}

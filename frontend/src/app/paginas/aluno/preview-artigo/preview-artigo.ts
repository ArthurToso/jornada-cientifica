import { CommonModule } from '@angular/common';
import { ChangeDetectionStrategy, Component, ElementRef, inject, OnDestroy, signal, ViewEncapsulation } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { Aviso } from '../../../compartilhado/aviso/aviso';
import { Botao } from '../../../compartilhado/botao/botao';
import { ArtigoService } from '../../../nucleo/artigo-service';
import { detalheDoErroEmBlob } from '../../../nucleo/download';
import { ArtigoPreview, SecaoPreview } from '../../../nucleo/modelos';

@Component({
  selector: 'jc-preview-artigo',
  imports: [CommonModule, Aviso, Botao],
  templateUrl: './preview-artigo.html',
  styleUrl: './preview-artigo.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
  encapsulation: ViewEncapsulation.None,
})
export class PreviewArtigo implements OnDestroy {
  private readonly rota = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly artigoService = inject(ArtigoService);
  private readonly elemento = inject(ElementRef<HTMLElement>);

  readonly preview = signal<ArtigoPreview | null>(null);
  readonly paginas = signal<SecaoPreview[][]>([[]]);
  readonly carregando = signal(true);
  readonly erro = signal<string | null>(null);
  readonly fase = signal(5);
  readonly voltarPara = signal<string | null>(null);
  readonly figuras = signal<Record<string, string>>({});
  readonly figurasComErro = signal<Set<string>>(new Set());
  readonly modoLeitura = signal<'rolagem' | 'pagina'>('rolagem');
  readonly paginaAtual = signal(0);
  readonly zoom = signal(100);
  readonly exportando = signal(false);
  readonly erroDaExportacao = signal<string | null>(null);
  private readonly urlsTemporarias = new Set<string>();
  private destruido = false;

  constructor() {
    this.rota.queryParamMap.subscribe((parametros) => {
      const fase = Number(parametros.get('fase') ?? '5');
      this.fase.set(Number.isInteger(fase) && fase >= 1 && fase <= 5 ? fase : 5);
      this.voltarPara.set(parametros.get('voltar'));
      this.carregar();
    });
  }

  /**
   * Baixa o pacote LaTeX para o Overleaf. RF86, JC0126.
   *
   * So o preview do artigo inteiro (Fase 5) oferece o botao: a exportacao sempre monta
   * ate a Fase 5, e num preview de fase anterior o aluno baixaria um artigo diferente
   * do que esta vendo (ou levaria 409 por secao faltando).
   */
  exportar(): void {
    this.exportando.set(true);
    this.erroDaExportacao.set(null);
    this.artigoService.exportarParaOverleaf().subscribe({
      next: () => this.exportando.set(false),
      error: async (erro: unknown) => {
        const mensagem = await detalheDoErroEmBlob(erro, 'Não foi possível exportar o artigo.');
        if (this.destruido) return;
        this.erroDaExportacao.set(mensagem);
        this.exportando.set(false);
      },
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
    this.destruido = true;
    this.liberarFiguras();
  }

  /**
   * O titulo como HTML de uma linha, ja escapado. Chega em dois formatos: TEXTO_CURTO
   * nas versoes enviadas antes da V41 e TEXTO_RICO (Delta) desde entao — quem decide e
   * o formato da submissao, nao o da etapa. Vai para [innerHTML], que o Angular ainda
   * sanitiza; strong, em, sub e sup passam.
   */
  tituloHtml(): string {
    const secao = this.preview()?.secoes.find((item) => item.chave === 'titulo');
    if (secao === undefined) {
      return this.escapar('Título ainda não submetido');
    }
    if (secao.formato !== 'TEXTO_RICO') {
      return this.escapar(secao.conteudo);
    }
    try {
      const delta = JSON.parse(secao.conteudo) as { ops?: Array<{ insert?: unknown; attributes?: Record<string, unknown> }> };
      return this.deltaEmLinha(delta.ops ?? []);
    } catch {
      return this.escapar(secao.conteudo);
    }
  }

  secoesDeConteudo(): SecaoPreview[] {
    return this.preview()?.secoes.filter((secao) => secao.chave !== 'titulo') ?? [];
  }

  paginasDoArtigo(): SecaoPreview[][] {
    return this.paginas();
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

  private paginar(preview: ArtigoPreview): void {
    const folha = document.createElement('article');
    folha.className = 'jc-artigo-folha jc-artigo-folha--primeira jc-artigo-medidor';
    folha.lang = 'pt-BR';
    const cabecalho = this.criarCabecalho(preview);
    const area = document.createElement('div');
    area.className = 'jc-artigo-pagina';
    folha.append(cabecalho, area);
    this.elemento.nativeElement.append(folha);

    const paginas: SecaoPreview[][] = [];
    let pagina: SecaoPreview[] = [];
    const tentarAdicionar = (secao: SecaoPreview, confirmar: boolean): boolean => {
      const elemento = this.criarSecao(secao);
      area.append(elemento);
      const cabe = area.scrollWidth <= area.clientWidth + 1
        && area.scrollHeight <= area.clientHeight + 1;
      if (!cabe || !confirmar) elemento.remove();
      if (cabe && confirmar) pagina.push(secao);
      return cabe;
    };
    const proximaPagina = (): void => {
      if (pagina.length === 0) return;
      paginas.push(pagina);
      pagina = [];
      area.replaceChildren();
      cabecalho.remove();
      folha.classList.remove('jc-artigo-folha--primeira');
    };

    try {
      for (const secao of this.secoesDeConteudo().concat(this.secaoDeReferencias(preview))) {
        let restante: SecaoPreview = { ...secao, figuras: [] };
        while (restante.conteudo || restante.titulo) {
          if (tentarAdicionar(restante, true)) break;

          const palavras = [...this.textoDaSecao(restante).matchAll(/\S+\s*/g)];
          let inicio = 1;
          let fim = palavras.length - 1;
          let melhorCorte = 0;
          while (inicio <= fim) {
            const meio = Math.floor((inicio + fim) / 2);
            const palavra = palavras[meio - 1];
            const corte = palavra.index + palavra[0].length;
            const [parte] = this.partirSecao(restante, corte);
            if (tentarAdicionar(parte, false)) {
              melhorCorte = corte;
              inicio = meio + 1;
            } else {
              fim = meio - 1;
            }
          }
          if (melhorCorte === 0) {
            if (pagina.length === 0) throw new Error('Uma seção não cabe na folha A4.');
            proximaPagina();
            continue;
          }
          const [parte, continuacao] = this.partirSecao(restante, melhorCorte);
          tentarAdicionar(parte, true);
          restante = continuacao;
          proximaPagina();
        }

        for (const figura of secao.figuras) {
          const item: SecaoPreview = { ...secao, titulo: '', conteudo: '', figuras: [figura] };
          if (!tentarAdicionar(item, true)) {
            proximaPagina();
            if (!tentarAdicionar(item, true)) throw new Error('Uma figura não cabe na folha A4.');
          }
        }
      }
      if (pagina.length > 0) paginas.push(pagina);
      this.paginas.set(paginas.length > 0 ? paginas : [[]]);
      this.paginaAtual.update((atual) => Math.min(atual, this.paginas().length - 1));
    } finally {
      folha.remove();
    }
  }

  private partirSecao(secao: SecaoPreview, corte: number): [SecaoPreview, SecaoPreview] {
    let primeiro = secao.conteudo.slice(0, corte);
    let restante = secao.conteudo.slice(corte);
    if (secao.formato === 'TEXTO_RICO') {
      try {
        const delta = JSON.parse(secao.conteudo) as { ops?: Array<{ insert?: unknown; attributes?: Record<string, unknown> }> };
        const antes: typeof delta.ops = [];
        const depois: typeof delta.ops = [];
        let posicao = 0;
        for (const operacao of delta.ops ?? []) {
          if (typeof operacao.insert !== 'string') continue;
          const local = Math.max(0, Math.min(operacao.insert.length, corte - posicao));
          if (local > 0) antes.push({ ...operacao, insert: operacao.insert.slice(0, local) });
          if (local < operacao.insert.length) depois.push({ ...operacao, insert: operacao.insert.slice(local) });
          posicao += operacao.insert.length;
        }
        primeiro = JSON.stringify({ ops: antes });
        restante = JSON.stringify({ ops: depois });
      } catch {
        // Conteúdo legado que não é Delta permanece como texto simples.
      }
    }
    return [
      { ...secao, conteudo: primeiro, figuras: [] },
      { ...secao, titulo: '', conteudo: restante, figuras: [] },
    ];
  }

  private criarCabecalho(preview: ArtigoPreview): HTMLElement {
    const cabecalho = document.createElement('header');
    cabecalho.className = 'jc-artigo-cabecalho';
    const titulo = document.createElement('h1');
    titulo.innerHTML = this.tituloHtml();
    cabecalho.append(titulo);
    for (const [classe, valor] of [
      ['jc-artigo-autor', preview.autor],
      ['jc-artigo-email', preview.email],
      ['jc-artigo-afiliacao', [preview.curso, preview.universidade].filter(Boolean).join(' · ')],
    ]) {
      if (!valor) continue;
      const linha = document.createElement('p');
      linha.className = classe;
      linha.textContent = valor;
      cabecalho.append(linha);
    }
    return cabecalho;
  }

  private secaoDeReferencias(preview: ArtigoPreview): SecaoPreview[] {
    if (!preview.referencias?.length) return [];
    const conteudo = preview.referencias.map((referencia, indice) => {
      const dados = [referencia.autores, referencia.titulo, referencia.veiculo, referencia.ano, referencia.doi];
      const descricao = dados.filter((parte) => parte !== null && parte !== '').join('. ');
      return `[${indice + 1}] ${descricao}${referencia.url ? '. ' + referencia.url : ''}`;
    }).join('\n\n');
    return [{ chave: 'referencias', titulo: 'REFERÊNCIAS', etapaId: '', formato: 'TEXTO_CURTO', conteudo, figuras: [] }];
  }

  private criarSecao(secao: SecaoPreview): HTMLElement {
    const elemento = document.createElement('section');
    elemento.className = 'jc-artigo-secao';
    if (secao.titulo) {
      const titulo = document.createElement('h2');
      titulo.textContent = secao.titulo;
      elemento.append(titulo);
    }
    if (secao.conteudo) {
      const texto = document.createElement(secao.formato === 'TEXTO_RICO' ? 'div' : 'p');
      texto.className = 'jc-artigo-texto';
      if (secao.formato === 'TEXTO_RICO') texto.innerHTML = this.conteudoRico(secao.conteudo, secao.titulo);
      else texto.textContent = this.conteudoSemTitulo(secao.conteudo, secao.titulo);
      elemento.append(texto);
    }
    for (const figura of secao.figuras) {
      const item = document.createElement('figure');
      item.className = 'jc-artigo-figura';
      const url = this.urlDaFigura(figura.arquivoId);
      if (url) {
        const imagem = document.createElement('img');
        imagem.src = url;
        imagem.alt = figura.legenda;
        item.append(imagem);
      } else {
        const aviso = document.createElement('p');
        aviso.className = 'jc-artigo-figura-carregando';
        aviso.textContent = 'Carregando figura...';
        item.append(aviso);
      }
      const legenda = document.createElement('figcaption');
      legenda.textContent = this.legendaDaFigura(figura);
      item.append(legenda);
      elemento.append(item);
    }
    return elemento;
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
    this.centralizarZoom();
  }

  aumentarZoom(): void {
    this.zoom.update((valor) => Math.min(150, valor + 10));
    this.centralizarZoom();
  }

  private centralizarZoom(): void {
    requestAnimationFrame(() => {
      // A largura do contêiner muda após o Angular aplicar o novo zoom.
      requestAnimationFrame(() => {
        if (this.destruido) return;
        const documento = this.elemento.nativeElement.querySelector('.jc-artigo-documento') as HTMLElement | null;
        if (documento) documento.scrollLeft = (documento.scrollWidth - documento.clientWidth) / 2;
      });
    });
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

  legendaDaFigura(figura: SecaoPreview['figuras'][number]): string {
    const legenda = /^Figura\s+\d+\s*[—–-]\s*/i.test(figura.legenda)
      ? figura.legenda
      : `Figura ${figura.ordem} — ${figura.legenda}`;
    return legenda + (figura.fonte ? ` Fonte: ${figura.fonte}` : '');
  }

  private atualizarPaginas(preview: ArtigoPreview): boolean {
    try {
      this.paginar(preview);
      return true;
    } catch {
      this.erro.set('Não foi possível paginar o artigo nesta fase.');
      this.carregando.set(false);
      return false;
    }
  }

  private carregar(): void {
    this.carregando.set(true);
    this.erro.set(null);
    this.preview.set(null);
    this.liberarFiguras();
    this.artigoService.preview(this.fase()).subscribe({
      next: (preview) => {
        if (this.destruido) return;
        this.preview.set(preview);
        this.paginas.set([[]]);
        this.paginaAtual.set(0);
        if (!this.atualizarPaginas(preview)) return;
        this.carregarFiguras(preview);
        this.carregando.set(false);
      },
      error: () => {
        if (this.destruido) return;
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
            if (this.destruido || this.preview() !== preview) return;
            const url = URL.createObjectURL(conteudo);
            this.urlsTemporarias.add(url);
            this.figuras.update((atuais) => ({ ...atuais, [figura.arquivoId]: url }));
            const imagem = new Image();
            imagem.src = url;
            imagem.decode().then(() => {
              if (!this.destruido && this.preview() === preview) this.atualizarPaginas(preview);
            }).catch(() => {
              if (!this.destruido && this.preview() === preview) this.atualizarPaginas(preview);
            });
          },
          error: () => {
            if (this.destruido || this.preview() !== preview) return;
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

  /**
   * Mesmo trabalho de deltaParaHtml, sem paragrafo: toda quebra vira espaco. Espelha
   * DeltaParaLatex.converterEmLinha no backend, para o preview e o PDF do Overleaf
   * mostrarem o mesmo titulo.
   */
  private deltaEmLinha(ops: Array<{ insert?: unknown; attributes?: Record<string, unknown> }>): string {
    let html = '';
    for (const operacao of ops) {
      if (typeof operacao.insert !== 'string') {
        continue;
      }
      const partes = operacao.insert.split('\n');
      for (let indice = 0; indice < partes.length; indice += 1) {
        html += this.formatarTrecho(partes[indice], operacao.attributes ?? {});
        if (indice < partes.length - 1) {
          html += ' ';
        }
      }
    }
    return html.trim();
  }

  private formatarTrecho(texto: string, atributos: Record<string, unknown>): string {
    if (typeof atributos['citacao'] === 'string') {
      const indice = this.preview()?.referencias?.findIndex((referencia) => referencia.id === atributos['citacao']) ?? -1;
      return indice < 0 ? '[?]' : `[${indice + 1}]`;
    }
    let resultado = this.escapar(texto);
    // Sub/sobrescrito existem na barra desde o inicio, mas o preview os ignorava; o
    // titulo (CO2, m2) e onde isso mais aparece.
    if (atributos['script'] === 'sub') resultado = `<sub>${resultado}</sub>`;
    if (atributos['script'] === 'super') resultado = `<sup>${resultado}</sup>`;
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

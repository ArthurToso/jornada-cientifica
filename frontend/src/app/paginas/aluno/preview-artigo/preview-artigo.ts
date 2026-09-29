import { CommonModule } from '@angular/common';
import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { ArtigoService } from '../../../nucleo/artigo-service';
import { API_BASE } from '../../../nucleo/api';
import { ArtigoPreview, SecaoPreview } from '../../../nucleo/modelos';

@Component({
  selector: 'jc-preview-artigo',
  imports: [CommonModule],
  templateUrl: './preview-artigo.html',
  styleUrl: './preview-artigo.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class PreviewArtigo {
  private readonly rota = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly artigoService = inject(ArtigoService);

  readonly preview = signal<ArtigoPreview | null>(null);
  readonly carregando = signal(true);
  readonly erro = signal<string | null>(null);
  readonly fase = signal(5);
  readonly voltarPara = signal<string | null>(null);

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

  titulo(): string {
    return this.preview()?.secoes.find((secao) => secao.chave === 'titulo')?.conteudo
      ?? 'Título ainda não submetido';
  }

  secoesDeConteudo(): SecaoPreview[] {
    return this.preview()?.secoes.filter((secao) => secao.chave !== 'titulo') ?? [];
  }

  conteudoRico(conteudo: string): string {
    try {
      const delta = JSON.parse(conteudo) as { ops?: Array<{ insert?: unknown; attributes?: Record<string, unknown> }> };
      return this.deltaParaHtml(delta.ops ?? []);
    } catch {
      return `<p>${this.escapar(conteudo)}</p>`;
    }
  }

  urlDaFigura(arquivoId: string): string {
    return `${API_BASE}/arquivos/${arquivoId}`;
  }

  private carregar(): void {
    this.carregando.set(true);
    this.erro.set(null);
    this.artigoService.preview(this.fase()).subscribe({
      next: (preview) => {
        this.preview.set(preview);
        this.carregando.set(false);
      },
      error: () => {
        this.erro.set('Não foi possível carregar o preview desta fase.');
        this.carregando.set(false);
      },
    });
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

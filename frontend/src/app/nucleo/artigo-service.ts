import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, map } from 'rxjs';
import { API_BASE } from './api';
import { dispararDownload, nomeDoContentDisposition } from './download';
import { ArtigoPreview, EdicaoFinal, ReferenciaBibliografica } from './modelos';

/** O nome que o backend usa hoje (ExportacaoArtigoService), se o cabecalho faltar. */
const NOME_DO_PACOTE = 'artigo-jornada.zip';

@Injectable({ providedIn: 'root' })
export class ArtigoService {
  private readonly http = inject(HttpClient);

  preview(fase: number) {
    return this.http.get<ArtigoPreview>(`${API_BASE}/artigo/preview?fase=${fase}`);
  }

  /** O rascunho da edicao final, uma secao por etapa de origem. RF86. */
  edicaoFinal() {
    return this.http.get<EdicaoFinal>(`${API_BASE}/artigo/edicao-final`);
  }

  /**
   * Baixa o artigo inteiro em LaTeX (.zip para o Overleaf), montado pelo valor do
   * momento da edicao final. RF86, JC0126, ADR-001.
   *
   * `observe: 'response'` entrega a resposta inteira, e nao so o corpo: e o que deixa
   * ler o nome do arquivo no Content-Disposition.
   */
  exportarParaOverleaf(): Observable<void> {
    return this.http
      .get(`${API_BASE}/artigo/exportacao`, { responseType: 'blob', observe: 'response' })
      .pipe(
        map((resposta) => {
          const nome = nomeDoContentDisposition(resposta.headers.get('Content-Disposition'), NOME_DO_PACOTE);
          dispararDownload(resposta.body ?? new Blob(), nome);
        }),
      );
  }

  figura(arquivoId: string) {
    return this.http.get(`${API_BASE}/arquivos/${arquivoId}`, { responseType: 'blob' });
  }

  referencias() {
    return this.http.get<ReferenciaBibliografica[]>(`${API_BASE}/artigo/referencias`);
  }

  cadastrarReferencia(dados: {
    titulo: string; autores: string; ano: number | null; veiculo: string | null;
    doi: string | null; tipo: ReferenciaBibliografica['tipo']; url: string | null;
  }) {
    return this.http.post<ReferenciaBibliografica>(`${API_BASE}/artigo/referencias`, dados);
  }
}

import { Injectable } from '@angular/core';
import { HttpClient, HttpEvent, HttpEventType } from '@angular/common/http';
import { Observable, filter, map } from 'rxjs';

import { API_BASE } from './api';
import { Arquivo, Submissao, SubmissaoNoHistorico } from './modelos';

/** Quanto de UM arquivo ja subiu, ou o metadado dele quando o envio terminou. */
export interface ProgressoDoEnvio {
  percentual: number;
  concluido: Arquivo | null;
}

/**
 * Producao do aluno numa etapa.
 *
 * Nao existe metodo de editar nem de apagar submissao, e isso e intencional:
 * submissao e imutavel (regra 1 do CLAUDE.md). Reenviar cria a versao seguinte.
 */
@Injectable({ providedIn: 'root' })
export class SubmissaoService {
  constructor(private readonly http: HttpClient) {}

  /** Historico da etapa, da versao mais recente para a mais antiga. */
  listarHistorico(etapaId: string): Observable<SubmissaoNoHistorico[]> {
    return this.http.get<SubmissaoNoHistorico[]>(
      `${API_BASE}/jornada/etapas/${etapaId}/submissoes`,
    );
  }

  /** Envia uma nova versao de texto. Leva a etapa para EM_ANALISE, mesmo se ja aprovada. */
  submeter(etapaId: string, conteudo: string): Observable<Submissao> {
    return this.http.post<Submissao>(`${API_BASE}/jornada/etapas/${etapaId}/submissoes`, {
      conteudo,
    });
  }

  /**
   * Sobe UM arquivo e acompanha o progresso dele.
   *
   * Um por chamada porque o servidor aceita um por requisicao (ver o Javadoc de
   * SubmissaoController.subirArquivo). `reportProgress` + `observe: 'events'` faz
   * o HttpClient emitir andamento durante o upload em vez de so a resposta final —
   * com PDF de dezenas de MB, uma barra parada e indistinguivel de uma tela travada.
   *
   * Subir NAO entrega nada: o arquivo so vira producao avaliada quando
   * submeterArquivos() for chamado com os ids devolvidos aqui.
   */
  subirArquivo(etapaId: string, arquivo: File): Observable<ProgressoDoEnvio> {
    const corpo = new FormData();
    corpo.append('arquivo', arquivo);

    return this.http
      .post<Arquivo>(`${API_BASE}/jornada/etapas/${etapaId}/arquivos`, corpo, {
        reportProgress: true,
        observe: 'events',
      })
      .pipe(
        // Sem o filtro, os eventos Sent e ResponseHeader — que nao carregam
        // andamento — zerariam a barra logo depois de ela chegar a 100%.
        filter(
          (evento) =>
            evento.type === HttpEventType.UploadProgress ||
            evento.type === HttpEventType.Response,
        ),
        map((evento) => traduzirEvento(evento)),
      );
  }

  /** Entrega os arquivos ja subidos como uma nova versao da etapa. */
  submeterArquivos(etapaId: string, arquivoIds: string[]): Observable<Submissao> {
    return this.http.post<Submissao>(
      `${API_BASE}/jornada/etapas/${etapaId}/submissoes/arquivos`,
      { arquivoIds },
    );
  }
}

function traduzirEvento(evento: HttpEvent<Arquivo>): ProgressoDoEnvio {
  if (evento.type === HttpEventType.UploadProgress) {
    // `total` vem indefinido quando o navegador nao sabe o tamanho; nesse caso a
    // tela fica em 0 ate o envio terminar, em vez de mostrar um numero inventado.
    const total = evento.total ?? 0;
    if (total === 0) {
      return { percentual: 0, concluido: null };
    }
    return { percentual: Math.round((evento.loaded / total) * 100), concluido: null };
  }

  if (evento.type === HttpEventType.Response && evento.body !== null) {
    return { percentual: 100, concluido: evento.body };
  }

  return { percentual: 100, concluido: null };
}

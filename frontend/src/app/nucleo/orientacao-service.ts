import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { API_BASE } from './api';
import { Arquivo, FaseParaProfessor, Orientacao } from './modelos';

/** Um item de PUT /professor/fases/{id}/nomes. */
export interface NomeDaEtapa {
  etapaId: string;
  nome: string;
}

/** Um item de PUT /professor/fases/{id}/dicas. Dicas em branco tiram o quadro do aluno. */
export interface DicasDaEtapa {
  etapaId: string;
  dicas: string;
}

/** Orientacao de uma fase: texto e anexos. RF13. */
@Injectable({ providedIn: 'root' })
export class OrientacaoService {
  constructor(private readonly http: HttpClient) {}

  listarFases(): Observable<FaseParaProfessor[]> {
    return this.http.get<FaseParaProfessor[]>(`${API_BASE}/professor/fases`);
  }

  /**
   * Troca o nome da fase e o das etapas listadas (RF90). Devolve a fase ja com os nomes
   * novos. O nome da medalha nao vai aqui: ele e da gamificacao, com rota propria.
   */
  renomearFase(faseId: string, nome: string, etapas: NomeDaEtapa[]): Observable<FaseParaProfessor> {
    return this.http.put<FaseParaProfessor>(`${API_BASE}/professor/fases/${faseId}/nomes`, {
      nome,
      etapas,
    });
  }

  /**
   * Troca as dicas das etapas listadas (RF22, JC0134). Devolve a fase ja com as dicas
   * novas, como renomearFase.
   */
  alterarDicas(faseId: string, etapas: DicasDaEtapa[]): Observable<FaseParaProfessor> {
    return this.http.put<FaseParaProfessor>(`${API_BASE}/professor/fases/${faseId}/dicas`, {
      etapas,
    });
  }

  /** Publica ou revisa o texto. Nao mexe nos anexos — eles tem rotas proprias. */
  publicarTexto(faseId: string, texto: string): Observable<Orientacao> {
    return this.http.put<Orientacao>(`${API_BASE}/professor/fases/${faseId}/orientacao`, {
      texto,
    });
  }

  /**
   * Acrescenta arquivos aos anexos da fase. Nao substitui os que ja estao la.
   *
   * Vai como FormData porque sao arquivos binarios. Todos entram sob o MESMO nome de
   * campo ("anexos"): e assim que o servidor recebe varias partes e as junta numa
   * lista. Repare que nao definimos o header Content-Type — o navegador precisa
   * gera-lo sozinho, porque ele inclui o "boundary" que separa uma parte da outra.
   * Fixando o header a mao, o boundary sumiria e o servidor nao conseguiria separar
   * os arquivos.
   *
   * Devolve a lista completa de anexos ja atualizada.
   */
  anexar(faseId: string, arquivos: File[]): Observable<Arquivo[]> {
    const formulario = new FormData();
    for (const arquivo of arquivos) {
      formulario.append('anexos', arquivo, arquivo.name);
    }
    return this.http.post<Arquivo[]>(
      `${API_BASE}/professor/fases/${faseId}/orientacao/anexos`,
      formulario,
    );
  }

  /** Exclui um anexo de vez: vinculo, metadado e o arquivo no disco. */
  excluirAnexo(faseId: string, arquivoId: string): Observable<void> {
    return this.http.delete<void>(
      `${API_BASE}/professor/fases/${faseId}/orientacao/anexos/${arquivoId}`,
    );
  }
}

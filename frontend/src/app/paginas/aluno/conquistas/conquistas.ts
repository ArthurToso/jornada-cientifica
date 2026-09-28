import { ChangeDetectionStrategy, Component, OnInit, inject, signal } from '@angular/core';

import { DatePipe } from '@angular/common';

import { GamificacaoService } from '../../../nucleo/gamificacao-service';
import { ArquivoService } from '../../../nucleo/arquivo-service';
import { Arquivo, Conquistas as ConquistasDoAluno } from '../../../nucleo/modelos';
import { Icone } from '../../../compartilhado/icone/icone';
import { Aviso } from '../../../compartilhado/aviso/aviso';
import { CabecalhoTela } from '../../../compartilhado/cabecalho-tela/cabecalho-tela';
import { imagemDaMedalha } from '../medalha-da-fase';

export type SituacaoDoNivel = 'passado' | 'atual' | 'futuro';

/**
 * Tela de conquistas: XP, nivel com barra de progresso, e os emblemas obtidos e
 * bloqueados. RF06, RF07, RF35. O aviso de subida de nivel (RF36) saiu daqui e foi
 * para o sino (JC0086).
 *
 * Os emblemas bloqueados aparecem de proposito, esmaecidos e com a descricao visivel:
 * e o que diz ao aluno o que ainda da para conquistar. Esconde-los transformaria a
 * tela num extrato do passado.
 */
@Component({
  selector: 'jc-conquistas',
  imports: [Icone, Aviso, CabecalhoTela, DatePipe],
  templateUrl: './conquistas.html',
  styleUrl: './conquistas.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class Conquistas implements OnInit {
  private readonly gamificacao = inject(GamificacaoService);
  private readonly arquivos = inject(ArquivoService);

  readonly conquistas = signal<ConquistasDoAluno | null>(null);
  readonly carregando = signal(true);
  readonly erro = signal<string | null>(null);

  /** A imagem do emblema e a medalha da fase que o concede (medalha-da-fase.ts). */
  readonly imagemDaMedalha = imagemDaMedalha;

  /** Onde cada degrau da escada fica em relacao ao nivel do aluno. */
  situacaoDoNivel(numero: number): SituacaoDoNivel {
    const atual = this.conquistas()?.nivel.numero ?? 0;
    if (numero < atual) {
      return 'passado';
    }
    if (numero === atual) {
      return 'atual';
    }
    return 'futuro';
  }

  /**
   * Uma coluna por emblema, como no canvas — a quantidade vem do banco (RNF14). Acima
   * de 5 a grade quebra em linhas, para os cards nao ficarem estreitos demais.
   */
  colunasDaGrade(quantidade: number): string {
    let colunas = quantidade;
    if (colunas > 5) {
      colunas = 5;
    }
    if (colunas < 1) {
      colunas = 1;
    }
    return `repeat(${colunas}, minmax(0, 1fr))`;
  }

  /** O anexo de um beneficio ganho (RF77). O download passa pelo token, como os outros. */
  baixarAnexo(anexo: Arquivo): void {
    this.arquivos.baixar(anexo.id, anexo.nomeOriginal).subscribe({
      error: () => this.erro.set(`Não foi possível baixar "${anexo.nomeOriginal}".`),
    });
  }

  ngOnInit(): void {
    this.carregar();
  }

  private carregar(): void {
    this.carregando.set(true);
    this.erro.set(null);

    this.gamificacao.buscarConquistas().subscribe({
      next: (conquistas) => {
        this.conquistas.set(conquistas);
        this.carregando.set(false);
      },
      error: () => {
        this.erro.set('Não foi possível carregar suas conquistas.');
        this.carregando.set(false);
      },
    });
  }
}

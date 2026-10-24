import { ChangeDetectionStrategy, Component, computed, inject, input, signal } from '@angular/core';

import { Arquivo, FormatoConteudo, SecaoGravadaDoArtigoFinal } from '../../nucleo/modelos';
import { ArquivoService } from '../../nucleo/arquivo-service';
import { VisualizadorRico } from '../visualizador-rico/visualizador-rico';
import { Icone } from '../icone/icone';
import { Aviso } from '../aviso/aviso';
import { ItemAnexo } from '../item-anexo/item-anexo';
import { Botao } from '../botao/botao';

/**
 * Desenha O QUE o aluno entregou numa submissao, seja qual for o formato.
 *
 * Existe porque a mesma producao e lida em varias telas — a conversa da etapa, o
 * resultado, o historico e o parecer do professor — e todas precisam tomar a mesma
 * decisao: TEXTO_CURTO interpola o texto, TEXTO_RICO desenha o Delta pelo Quill,
 * ARQUIVOS lista os PDFs para baixar e ARTIGO_FINAL desenha cada secao do artigo com o
 * titulo dela, cada uma pela mesma regra dos dois formatos de texto. Se cada tela decidisse por conta,
 * uma delas acabaria imprimindo o JSON cru de um Delta, ou o conteudo nulo de uma
 * submissao de arquivos.
 *
 * Quem decide o formato e o backend (campo `formato` da submissao, gravado no envio),
 * nunca esta tela.
 */
@Component({
  selector: 'jc-producao-submissao',
  imports: [VisualizadorRico, Icone, Aviso, ItemAnexo, Botao],
  templateUrl: './producao-submissao.html',
  styleUrl: './producao-submissao.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ProducaoSubmissao {
  private readonly arquivos = inject(ArquivoService);

  readonly formato = input.required<FormatoConteudo>();
  readonly conteudo = input<string | null>(null);
  readonly anexos = input<Arquivo[]>([]);

  readonly baixandoId = signal<string | null>(null);
  readonly erro = signal<string | null>(null);

  readonly ehArquivos = computed(() => this.formato() === 'ARQUIVOS');

  readonly ehTextoRico = computed(() => this.formato() === 'TEXTO_RICO');

  readonly ehArtigoFinal = computed(() => this.formato() === 'ARTIGO_FINAL');

  /**
   * As secoes de um ARTIGO_FINAL. O servidor so grava JSON valido (ConteudoArtigoFinal),
   * entao o catch nao e caminho esperado: existe para uma falha virar "nada a mostrar"
   * em vez de derrubar a tela do professor.
   */
  readonly secoesDoArtigoFinal = computed<SecaoGravadaDoArtigoFinal[]>(() => {
    const conteudo = this.conteudo();
    if (!this.ehArtigoFinal() || conteudo === null) {
      return [];
    }
    try {
      const lido = JSON.parse(conteudo) as { secoes?: SecaoGravadaDoArtigoFinal[] };
      return lido.secoes ?? [];
    } catch {
      return [];
    }
  });

  baixar(anexo: Arquivo): void {
    this.baixandoId.set(anexo.id);
    this.erro.set(null);
    this.arquivos.baixar(anexo.id, anexo.nomeOriginal).subscribe({
      next: () => this.baixandoId.set(null),
      error: () => {
        this.baixandoId.set(null);
        this.erro.set(`Não foi possível baixar "${anexo.nomeOriginal}".`);
      },
    });
  }
}

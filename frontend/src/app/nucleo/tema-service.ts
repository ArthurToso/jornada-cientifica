import { DOCUMENT } from '@angular/common';
import { Injectable, inject, signal } from '@angular/core';

export type Tema = 'escuro' | 'claro';

const CHAVE_TEMA = 'jc-tema';
const TEMA_PADRAO: Tema = 'escuro';

/**
 * Tema visual da plataforma (JC0078, design.md secao 2). RNF01.
 *
 * O tema e so o atributo `data-tema` no <html>: o _tokens.scss tem um bloco de
 * custom properties para cada valor, e nenhum componente sabe qual tema esta ativo.
 *
 * A preferencia e do navegador, nao do usuario: fica no localStorage e vale tambem
 * no login, antes de existir sessao. O prefers-color-scheme do sistema operacional e
 * ignorado de proposito — o sistema sempre comeca no escuro (decisao de 24/09/2026).
 *
 * Todo acesso ao localStorage fica em try/catch: em navegacao privada ou com
 * armazenamento bloqueado, o proprio `localStorage.getItem` lanca excecao. Nesse caso
 * o tema continua trocando na sessao, so nao e lembrado depois.
 */
@Injectable({ providedIn: 'root' })
export class TemaService {
  private readonly documento = inject(DOCUMENT);
  private readonly temaAtual = signal<Tema>(TEMA_PADRAO);

  readonly tema = this.temaAtual.asReadonly();

  /**
   * Chamado uma vez na subida da aplicacao (provideAppInitializer, em app.config.ts),
   * antes do primeiro render. Assim quem escolheu o claro nao ve a tela piscar escura.
   */
  aplicarTemaSalvo(): void {
    const salvo: Tema = this.lerTemaSalvo();
    this.aplicar(salvo);
  }

  escolher(tema: Tema): void {
    this.aplicar(tema);
    this.salvar(tema);
  }

  private aplicar(tema: Tema): void {
    this.temaAtual.set(tema);
    this.documento.documentElement.setAttribute('data-tema', tema);
  }

  private lerTemaSalvo(): Tema {
    let valor: string | null = null;
    try {
      valor = localStorage.getItem(CHAVE_TEMA);
    } catch {
      return TEMA_PADRAO;
    }

    // Qualquer coisa que nao seja 'claro' (chave ausente, valor antigo, digitado a mao
    // no DevTools) cai no padrao.
    if (valor === 'claro') {
      return 'claro';
    }
    return TEMA_PADRAO;
  }

  private salvar(tema: Tema): void {
    try {
      localStorage.setItem(CHAVE_TEMA, tema);
    } catch {
      // Sem armazenamento: o tema ja foi aplicado na tela, so nao sera lembrado.
    }
  }
}

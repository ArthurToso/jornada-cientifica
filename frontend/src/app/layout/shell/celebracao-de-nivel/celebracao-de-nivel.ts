import { ChangeDetectionStrategy, Component, computed, input, output } from '@angular/core';

import { Botao } from '../../../compartilhado/botao/botao';
import { Icone } from '../../../compartilhado/icone/icone';
import { Modal } from '../../../compartilhado/modal/modal';
import { ProgressoDeNivel } from '../../../nucleo/modelos';

/**
 * Pop-up que celebra a subida de nivel (JC0113). So desenha: quem decide quando ele
 * aparece, e o que fazer ao fechar, e o Shell.
 *
 * Todo texto sai do ProgressoDeNivel que veio de GET /gamificacao/conquistas, ou seja,
 * de gam_nivel: nenhum nome de nivel e fixado aqui. A medalha segue a convencao
 * medalha-nivel{numero}.svg, como as de fase seguem medalha-fase{ordem}.png.
 */
@Component({
  selector: 'jc-celebracao-de-nivel',
  imports: [Botao, Icone, Modal],
  templateUrl: './celebracao-de-nivel.html',
  styleUrl: './celebracao-de-nivel.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class CelebracaoDeNivel {
  readonly nivel = input.required<ProgressoDeNivel>();
  readonly xpTotal = input.required<number>();

  readonly fechar = output<void>();
  readonly verConquistas = output<void>();

  /* Titulo neutro, sem flexao de genero ("Você chegou ao nível Redator!"), decisao do
     usuario em 23/10/2026 — o mesmo cuidado do aviso de matricula (JC0084). */
  readonly titulo = computed(() => `Você chegou ao nível ${this.nivel().nome}!`);

  readonly imagemDaMedalha = computed(() => `medalha-nivel${this.nivel().numero}.svg`);

  readonly descricaoDaMedalha = computed(() => `Medalha do nível ${this.nivel().nome}`);

  readonly textoDoXp = computed(() => `Nível ${this.nivel().numero} alcançado com ${this.xpTotal()} XP.`);

  /** No ultimo nivel nao ha proximo: a frase e a mesma da tela de Conquistas. */
  readonly textoDoProximo = computed(() => {
    const nivel = this.nivel();
    if (nivel.xpMinimoDoProximoNivel === null || nivel.nomeDoProximoNivel === null) {
      return 'Você chegou ao último nível da jornada.';
    }
    return `Próximo nível: ${nivel.nomeDoProximoNivel}, a partir de ${nivel.xpMinimoDoProximoNivel} XP.`;
  });
}

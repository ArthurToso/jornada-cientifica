import { ChangeDetectionStrategy, Component, OnInit, computed, inject, signal } from '@angular/core';

import { Cartao } from '../../../compartilhado/cartao/cartao';
import { GamificacaoService } from '../../../nucleo/gamificacao-service';
import { Conquistas as ConquistasDoAluno, EmblemaConquista } from '../../../nucleo/modelos';
import { Icone } from '../../../compartilhado/icone/icone';
import { Aviso } from '../../../compartilhado/aviso/aviso';
import { CabecalhoTela } from '../../../compartilhado/cabecalho-tela/cabecalho-tela';

/**
 * Tela de conquistas: XP, nivel com barra de progresso, e os emblemas obtidos e
 * bloqueados. RF06, RF07, RF35, RF36.
 *
 * Os emblemas bloqueados aparecem de proposito, esmaecidos e com a descricao visivel:
 * e o que diz ao aluno o que ainda da para conquistar. Esconde-los transformaria a
 * tela num extrato do passado.
 */
@Component({
  selector: 'jc-conquistas',
  imports: [Cartao, Icone, Aviso, CabecalhoTela],
  templateUrl: './conquistas.html',
  styleUrl: './conquistas.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class Conquistas implements OnInit {
  private readonly gamificacao = inject(GamificacaoService);

  readonly conquistas = signal<ConquistasDoAluno | null>(null);
  readonly carregando = signal(true);
  readonly erro = signal<string | null>(null);

  readonly obtidos = computed<EmblemaConquista[]>(() =>
    (this.conquistas()?.emblemas ?? []).filter((emblema) => emblema.obtido),
  );

  readonly bloqueados = computed<EmblemaConquista[]>(() =>
    (this.conquistas()?.emblemas ?? []).filter((emblema) => !emblema.obtido),
  );

  ngOnInit(): void {
    this.carregar();
  }

  /**
   * Some com o aviso na hora, sem esperar o servidor: se o POST falhar, a notificacao
   * volta a aparecer no proximo carregamento da tela. E o comportamento certo para um
   * aviso — insistir num erro de rede aqui atrapalharia mais que ajudaria.
   */
  dispensarNotificacao(notificacaoId: string): void {
    const atual = this.conquistas();
    if (atual === null) {
      return;
    }
    this.conquistas.set({
      ...atual,
      notificacoesNaoLidas: atual.notificacoesNaoLidas.filter(
        (notificacao) => notificacao.id !== notificacaoId,
      ),
    });
    this.gamificacao.marcarNotificacaoComoLida(notificacaoId).subscribe({
      error: () => {
        // Silencioso de proposito: ver o comentario acima.
      },
    });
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

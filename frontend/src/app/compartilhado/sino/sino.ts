import {
  ChangeDetectionStrategy,
  Component,
  ElementRef,
  computed,
  inject,
  signal,
  viewChild,
} from '@angular/core';
import { Router, RouterLink } from '@angular/router';

import { AuthService } from '../../nucleo/auth/auth-service';
import { Notificacao } from '../../nucleo/modelos';
import { NotificacaoService } from '../../nucleo/notificacao-service';
import { Vazio } from '../vazio/vazio';
import { tempoDecorrido } from '../tempo-decorrido';

/** Quantas notificacoes o painel mostra (JC0043); a lista completa fica em /notificacoes. */
const ITENS_NO_PAINEL = 10;

/**
 * O sino do topo (design.md secao 8, RF79), para aluno e professor.
 *
 * O numero vem do signal do NotificacaoService, que o Shell mantem atualizado. Abrir o
 * painel busca as 10 mais recentes e NAO marca nada como lido: so o clique num aviso (ou
 * "Marcar todas") marca. Assim, dar uma olhada no sino nao some com o que a pessoa ainda
 * nao leu de verdade.
 *
 * O desenho e um sino com cara de disco voador (JC0102, quadro C1 da pagina Sino do
 * canvas): o alien mora na cupula, que e o corpo do sino, e a borda e o casco com as
 * luzes. Sao so dois estados, e quem escolhe e o numero de nao lidas: com zero, o sino
 * flutua parado; com uma ou mais, ele toca sem parar (balanca, badalo, aneis de radar)
 * ate a pessoa ler tudo. Toda a animacao e CSS e some com prefers-reduced-motion.
 *
 * Teclado: o botao tem aria-expanded; Esc e o clique fora fecham, e o foco volta ao
 * sino — mesmo cuidado do jc-modal. Os ouvintes de documento moram no `host`, e o
 * Angular os remove sozinho quando o sino sai da tela.
 */
@Component({
  selector: 'jc-sino',
  imports: [RouterLink, Vazio],
  templateUrl: './sino.html',
  styleUrl: './sino.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
  host: {
    '(document:keydown.escape)': 'fecharPeloTeclado()',
    '(document:click)': 'fecharSeClicouFora($event)',
  },
})
export class Sino {
  private readonly notificacoes = inject(NotificacaoService);
  private readonly router = inject(Router);
  private readonly auth = inject(AuthService);
  private readonly elemento = inject(ElementRef<HTMLElement>);

  private readonly botao = viewChild.required<ElementRef<HTMLButtonElement>>('botao');

  readonly aberto = signal(false);
  readonly carregando = signal(false);
  readonly recentes = signal<Notificacao[]>([]);

  readonly naoLidas = this.notificacoes.naoLidas;

  /** Liga o sino tocando e os aneis de radar enquanto houver alguma nao lida (JC0102). */
  readonly temNaoLidas = computed(() => this.naoLidas() > 0);

  /** Acima de 9 a pastilha diz "9+": o numero exato fica no aria-label. */
  readonly textoDaPastilha = computed(() => {
    const quantidade = this.naoLidas();
    if (quantidade > 9) {
      return '9+';
    }
    return String(quantidade);
  });

  readonly rotuloDoBotao = computed(() => {
    const quantidade = this.naoLidas();
    if (quantidade === 0) {
      return 'Notificações, nenhuma não lida';
    }
    if (quantidade === 1) {
      return 'Notificações, 1 não lida';
    }
    return `Notificações, ${quantidade} não lidas`;
  });

  readonly tempoDecorrido = tempoDecorrido;

  /**
   * A pagina completa existe dos dois lados (/aluno/notificacoes e
   * /professor/notificacoes), como Configuracoes: o link segue o papel de quem esta logado.
   */
  readonly rotaDaPagina = computed(() => {
    if (this.auth.papel() === 'PROFESSOR') {
      return '/professor/notificacoes';
    }
    return '/aluno/notificacoes';
  });

  alternar(): void {
    if (this.aberto()) {
      this.fechar();
      return;
    }
    this.aberto.set(true);
    this.carregarRecentes();
  }

  abrirNotificacao(notificacao: Notificacao): void {
    this.fechar();
    if (notificacao.lida) {
      this.router.navigateByUrl(notificacao.link);
      return;
    }
    // Navega mesmo se marcar falhar: ir ate o aviso e o que a pessoa pediu.
    this.notificacoes.marcarComoLida(notificacao.id).subscribe({
      next: () => this.router.navigateByUrl(notificacao.link),
      error: () => this.router.navigateByUrl(notificacao.link),
    });
  }

  marcarTodas(): void {
    this.notificacoes.marcarTodasComoLidas().subscribe(() => {
      const lidas: Notificacao[] = [];
      for (const notificacao of this.recentes()) {
        lidas.push({ ...notificacao, lida: true });
      }
      this.recentes.set(lidas);
    });
  }

  fecharPeloTeclado(): void {
    if (!this.aberto()) {
      return;
    }
    this.fechar();
    this.botao().nativeElement.focus();
  }

  /** O clique no proprio sino ou dentro do painel nao conta como "fora". */
  fecharSeClicouFora(evento: MouseEvent): void {
    if (!this.aberto()) {
      return;
    }
    const alvo = evento.target;
    if (alvo instanceof Node && this.elemento.nativeElement.contains(alvo)) {
      return;
    }
    this.fechar();
  }

  fechar(): void {
    this.aberto.set(false);
  }

  private carregarRecentes(): void {
    this.carregando.set(true);
    this.notificacoes.listar(0, ITENS_NO_PAINEL).subscribe({
      next: (pagina) => {
        this.recentes.set(pagina.itens);
        this.carregando.set(false);
      },
      error: () => {
        this.recentes.set([]);
        this.carregando.set(false);
      },
    });
  }
}

import {
  ChangeDetectionStrategy,
  Component,
  DestroyRef,
  OnInit,
  computed,
  effect,
  inject,
  signal,
  untracked,
} from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { timer } from 'rxjs';
import {
  ActivatedRouteSnapshot,
  NavigationEnd,
  Router,
  RouterLink,
  RouterLinkActive,
  RouterOutlet,
} from '@angular/router';

import { Icone, NomeIcone } from '../../compartilhado/icone/icone';
import { Avatar, CorDoAvatar } from '../../compartilhado/avatar/avatar';
import { AuthService } from '../../nucleo/auth/auth-service';
import { GamificacaoService } from '../../nucleo/gamificacao-service';
import { JornadaService } from '../../nucleo/jornada-service';
import { Notificacao } from '../../nucleo/modelos';
import { NotificacaoService } from '../../nucleo/notificacao-service';
import { CelebracaoDeNivel } from './celebracao-de-nivel/celebracao-de-nivel';

/** De quanto em quanto tempo o sino pergunta se ha aviso novo (ADR-010 secao 4). */
const INTERVALO_DO_SINO_MS = 60 * 1000;

interface ItemDeMenu {
  rotulo: string;
  rota: string;
  icone: NomeIcone;
}

/**
 * Moldura de toda tela autenticada: menu lateral fixo a esquerda + conteudo
 * roteado a direita. RF05 (identificacao do usuario e progresso sempre visiveis).
 *
 * O XP e o nivel vem do signal de GamificacaoService (GET /api/gamificacao/conquistas),
 * e nao mais da trilha: desde a migration V13 o XP e do modulo gamificacao (ADR-005).
 * O shell so garante que os dois estejam carregados uma vez; quem muda o progresso
 * (envio de submissao, parecer do professor) manda recarregar.
 *
 * O shell tambem decide o fundo calmo (design.md secao 5): quem sabe se a tela e de
 * trabalho e a rota (`data: { fundoCalmo: true }` em app.routes.ts), e quem desenha o
 * fundo e o shell. Assim nenhuma pagina precisa conhecer o fundo espacial.
 *
 * E o shell que abre o pop-up de subida de nivel (JC0113), porque ele fica na tela em
 * toda rota do aluno e ja e quem atualiza o contador do sino.
 */
@Component({
  selector: 'jc-shell',
  imports: [Avatar, CelebracaoDeNivel, RouterOutlet, RouterLink, RouterLinkActive, Icone],
  templateUrl: './shell.html',
  styleUrl: './shell.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class Shell implements OnInit {
  private readonly auth = inject(AuthService);
  private readonly jornada = inject(JornadaService);
  private readonly gamificacao = inject(GamificacaoService);
  private readonly notificacoes = inject(NotificacaoService);
  private readonly router = inject(Router);
  private readonly destroyRef = inject(DestroyRef);

  readonly fundoCalmo = signal(false);

  readonly usuario = this.auth.usuario;
  readonly ehAluno = computed(() => this.auth.papel() === 'ALUNO');

  /** Iniciais do avatar: primeira e ultima palavra do nome ("Ana Beatriz Souza" -> "AS"). */
  /** Avatar turquesa para aluno e roxo para professor (design.md secao 6). */
  readonly corDoAvatar = computed<CorDoAvatar>(() => {
    if (this.ehAluno()) {
      return 'aluno';
    }
    return 'professor';
  });

  readonly xpTotal = computed(() => this.gamificacao.conquistas()?.xpTotal ?? null);
  readonly nivel = computed(() => this.gamificacao.conquistas()?.nivel ?? null);

  /**
   * Os avisos NIVEL_ALCANCADO que o pop-up aberto esta celebrando. Lista vazia = pop-up
   * fechado. Sao guardados para serem marcados como lidos ao fechar: e isso que faz o
   * pop-up aparecer uma unica vez por nivel, mesmo em outro computador ou depois do F5.
   */
  readonly avisosDeNivel = signal<Notificacao[]>([]);
  readonly celebracaoAberta = computed(() => this.avisosDeNivel().length > 0);

  // Ultimo valor do contador do sino que o effect viu; so a subida dispara a consulta.
  private ultimaContagem = 0;
  // Evita duas consultas ao mesmo tempo (o contador pode subir de novo antes da resposta).
  private verificandoNivel = false;

  constructor() {
    /*
     * effect() roda de novo sempre que um signal lido dentro dele muda — aqui, so o
     * contador de nao lidas. Quando ele SOBE, pode ter chegado um aviso de nivel; quando
     * desce (o aluno leu algo), nao ha nada a celebrar. O primeiro numero depois do login
     * conta como subida (de 0), entao um nivel alcancado com o aluno fora tambem aparece.
     * untracked: o que a verificacao le (papel, pop-up aberto) nao vira dependencia do
     * effect, senao ele rodaria de novo a cada mudanca deles.
     */
    effect(() => {
      const contagem = this.notificacoes.naoLidas();
      const subiu = contagem > this.ultimaContagem;
      this.ultimaContagem = contagem;
      if (subiu) {
        untracked(() => this.verificarSubidaDeNivel());
      }
    });
  }

  readonly itens = computed<ItemDeMenu[]>(() => {
    if (this.ehAluno()) {
      return [
        { rotulo: 'Dashboard', rota: '/aluno/dashboard', icone: 'painel' },
        { rotulo: 'Conquistas', rota: '/aluno/conquistas', icone: 'medalha' },
        { rotulo: 'Minha turma', rota: '/aluno/turma', icone: 'turma' },
        { rotulo: 'Biblioteca', rota: '/aluno/biblioteca', icone: 'livro' },
        { rotulo: 'Comunidade', rota: '/aluno/comunidade', icone: 'conversa' },
        { rotulo: 'Configurações', rota: '/aluno/configuracoes', icone: 'engrenagem' },
      ];
    }
    return [
      { rotulo: 'Avaliações', rota: '/professor/avaliacoes', icone: 'avaliacoes' },
      { rotulo: 'Orientações', rota: '/professor/orientacoes', icone: 'orientacoes' },
      { rotulo: 'Turmas', rota: '/professor/turmas', icone: 'turma' },
      { rotulo: 'Benefícios', rota: '/professor/beneficios', icone: 'medalha' },
      { rotulo: 'Biblioteca', rota: '/professor/biblioteca', icone: 'livro' },
      { rotulo: 'Comunidade', rota: '/professor/comunidade', icone: 'conversa' },
      { rotulo: 'Configurações', rota: '/professor/configuracoes', icone: 'engrenagem' },
    ];
  });

  ngOnInit(): void {
    this.fundoCalmo.set(this.rotaAtualPedeFundoCalmo());

    // O shell continua na tela enquanto o aluno navega entre as rotas-filhas, entao o
    // ngOnInit so roda uma vez: e o NavigationEnd que avisa cada troca de tela.
    // takeUntilDestroyed encerra a inscricao quando o shell sai (no logout); sem ele,
    // cada login deixaria uma inscricao a mais viva no Router.
    this.router.events.pipe(takeUntilDestroyed(this.destroyRef)).subscribe((evento) => {
      if (evento instanceof NavigationEnd) {
        this.fundoCalmo.set(this.rotaAtualPedeFundoCalmo());
        this.notificacoes.atualizarContador();
      }
    });

    // O sino tambem se atualiza sozinho, sem troca de tela. timer(0, 60s) dispara ja e
    // depois a cada minuto; takeUntilDestroyed para o relogio quando o shell sai da
    // tela (no logout), entao a consulta so roda com alguem logado. E consulta
    // periodica de proposito, e nao WebSocket: ver ADR-010 secao 4.
    timer(0, INTERVALO_DO_SINO_MS)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(() => this.notificacoes.atualizarContador());

    if (this.ehAluno()) {
      this.jornada.garantirTrilhaCarregada();
      this.gamificacao.garantirConquistasCarregadas();
    }
  }

  /** Desce ate a rota-filha mais funda, que e a tela aberta, e le o dado dela. */
  private rotaAtualPedeFundoCalmo(): boolean {
    let rota: ActivatedRouteSnapshot = this.router.routerState.snapshot.root;
    while (rota.firstChild !== null) {
      rota = rota.firstChild;
    }
    return rota.data['fundoCalmo'] === true;
  }

  /**
   * Procura aviso de nivel nao lido e, se houver, abre o pop-up. Antes de abrir, recarrega
   * as conquistas: o pop-up e o menu lateral precisam do nivel novo, e o nivel em memoria
   * pode ser de antes da aprovacao que rendeu o XP.
   */
  private verificarSubidaDeNivel(): void {
    if (!this.ehAluno() || this.celebracaoAberta() || this.verificandoNivel) {
      return;
    }
    this.verificandoNivel = true;
    this.notificacoes.buscarSubidasDeNivelNaoLidas().subscribe({
      next: (avisos) => {
        if (avisos.length === 0) {
          this.verificandoNivel = false;
          return;
        }
        this.gamificacao.buscarConquistas().subscribe({
          next: () => {
            this.avisosDeNivel.set(avisos);
            this.verificandoNivel = false;
          },
          error: () => {
            this.verificandoNivel = false;
          },
        });
      },
      error: () => {
        // Sem a lista, nao ha o que celebrar agora; a proxima subida do contador tenta de novo.
        this.verificandoNivel = false;
      },
    });
  }

  /**
   * Fecha o pop-up e marca como lidos os avisos que ele mostrou. Se a marcacao falhar, o
   * aviso continua nao lido no sino e o pop-up volta no proximo login — melhor repetir a
   * celebracao do que perde-la.
   */
  fecharCelebracao(): void {
    const avisos = this.avisosDeNivel();
    this.avisosDeNivel.set([]);
    for (const aviso of avisos) {
      this.notificacoes.marcarComoLida(aviso.id).subscribe({
        error: () => {
          // fica nao lido; ver o comentario do metodo
        },
      });
    }
  }

  verConquistas(): void {
    this.fecharCelebracao();
    this.router.navigate(['/aluno/conquistas']);
  }

  /** Encerra a sessao pelo botao Sair do menu. RF04. */
  sair(): void {
    this.avisosDeNivel.set([]);
    this.ultimaContagem = 0;
    this.auth.sair();
    this.jornada.limpar();
    this.gamificacao.limpar();
    this.notificacoes.limpar();
    this.router.navigate(['/login']);
  }
}

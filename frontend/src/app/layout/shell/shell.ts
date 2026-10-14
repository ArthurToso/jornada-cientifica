import {
  ChangeDetectionStrategy,
  Component,
  DestroyRef,
  OnInit,
  computed,
  inject,
  signal,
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
import { NotificacaoService } from '../../nucleo/notificacao-service';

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
 */
@Component({
  selector: 'jc-shell',
  imports: [Avatar, RouterOutlet, RouterLink, RouterLinkActive, Icone],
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

  sair(): void {
    this.auth.sair();
    this.jornada.limpar();
    this.gamificacao.limpar();
    this.notificacoes.limpar();
    this.router.navigate(['/login']);
  }
}

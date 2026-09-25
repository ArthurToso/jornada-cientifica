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
import {
  ActivatedRouteSnapshot,
  NavigationEnd,
  Router,
  RouterLink,
  RouterLinkActive,
  RouterOutlet,
} from '@angular/router';

import { Icone, NomeIcone } from '../../compartilhado/icone/icone';
import { AuthService } from '../../nucleo/auth/auth-service';
import { GamificacaoService } from '../../nucleo/gamificacao-service';
import { JornadaService } from '../../nucleo/jornada-service';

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
  imports: [RouterOutlet, RouterLink, RouterLinkActive, Icone],
  templateUrl: './shell.html',
  styleUrl: './shell.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class Shell implements OnInit {
  private readonly auth = inject(AuthService);
  private readonly jornada = inject(JornadaService);
  private readonly gamificacao = inject(GamificacaoService);
  private readonly router = inject(Router);
  private readonly destroyRef = inject(DestroyRef);

  readonly fundoCalmo = signal(false);

  readonly usuario = this.auth.usuario;
  readonly ehAluno = computed(() => this.auth.papel() === 'ALUNO');

  /** Iniciais do avatar: primeira e ultima palavra do nome ("Ana Beatriz Souza" -> "AS"). */
  readonly iniciais = computed(() => iniciaisDoNome(this.usuario()?.nomeCompleto ?? ''));

  readonly xpTotal = computed(() => this.gamificacao.conquistas()?.xpTotal ?? null);
  readonly nivel = computed(() => this.gamificacao.conquistas()?.nivel ?? null);

  readonly itens = computed<ItemDeMenu[]>(() => {
    if (this.ehAluno()) {
      return [
        { rotulo: 'Dashboard', rota: '/aluno/dashboard', icone: 'painel' },
        { rotulo: 'Conquistas', rota: '/aluno/conquistas', icone: 'medalha' },
        { rotulo: 'Minha turma', rota: '/aluno/turma', icone: 'turma' },
        { rotulo: 'Configurações', rota: '/aluno/configuracoes', icone: 'engrenagem' },
      ];
    }
    return [
      { rotulo: 'Avaliações', rota: '/professor/avaliacoes', icone: 'avaliacoes' },
      { rotulo: 'Orientações', rota: '/professor/orientacoes', icone: 'orientacoes' },
      { rotulo: 'Turmas', rota: '/professor/turmas', icone: 'turma' },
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
      }
    });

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
    this.router.navigate(['/login']);
  }
}

/**
 * Iniciais para o avatar. Nome de uma palavra so da uma letra; nome vazio da vazio.
 * Fica fora da classe porque nao depende de nada do componente — e o teste chama direto.
 */
export function iniciaisDoNome(nome: string): string {
  const palavras: string[] = [];
  for (const parte of nome.trim().split(' ')) {
    if (parte !== '') {
      palavras.push(parte);
    }
  }
  if (palavras.length === 0) {
    return '';
  }
  const primeira = palavras[0].charAt(0);
  if (palavras.length === 1) {
    return primeira.toUpperCase();
  }
  const ultima = palavras[palavras.length - 1].charAt(0);
  return (primeira + ultima).toUpperCase();
}

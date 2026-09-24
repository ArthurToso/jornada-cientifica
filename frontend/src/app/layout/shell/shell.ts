import { ChangeDetectionStrategy, Component, OnInit, computed, inject } from '@angular/core';
import { Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';

import { SeletorTema } from '../../compartilhado/seletor-tema/seletor-tema';
import { AuthService } from '../../nucleo/auth/auth-service';
import { GamificacaoService } from '../../nucleo/gamificacao-service';
import { JornadaService } from '../../nucleo/jornada-service';

interface ItemDeMenu {
  rotulo: string;
  rota: string;
  icone: string;
}

/**
 * Moldura de toda tela autenticada: menu lateral fixo a esquerda + conteudo
 * roteado a direita. RF05 (identificacao do usuario e progresso sempre visiveis).
 *
 * O XP e o nivel vem do signal de GamificacaoService (GET /api/gamificacao/conquistas),
 * e nao mais da trilha: desde a migration V13 o XP e do modulo gamificacao (ADR-005).
 * O shell so garante que os dois estejam carregados uma vez; quem muda o progresso
 * (envio de submissao, parecer do professor) manda recarregar.
 */
@Component({
  selector: 'jc-shell',
  imports: [RouterOutlet, RouterLink, RouterLinkActive, SeletorTema],
  templateUrl: './shell.html',
  styleUrl: './shell.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class Shell implements OnInit {
  private readonly auth = inject(AuthService);
  private readonly jornada = inject(JornadaService);
  private readonly gamificacao = inject(GamificacaoService);
  private readonly router = inject(Router);

  readonly usuario = this.auth.usuario;
  readonly ehAluno = computed(() => this.auth.papel() === 'ALUNO');

  readonly papelPorExtenso = computed(() => {
    if (this.auth.papel() === 'PROFESSOR') {
      return 'Professor';
    }
    return 'Aluno pesquisador';
  });

  readonly xpTotal = computed(() => this.gamificacao.conquistas()?.xpTotal ?? null);
  readonly nivel = computed(() => this.gamificacao.conquistas()?.nivel ?? null);

  readonly itens = computed<ItemDeMenu[]>(() => {
    if (this.ehAluno()) {
      return [
        { rotulo: 'Dashboard', rota: '/aluno/dashboard', icone: '▦' },
        { rotulo: 'Conquistas', rota: '/aluno/conquistas', icone: '★' },
        { rotulo: 'Minha turma', rota: '/aluno/turma', icone: '🎓' },
        { rotulo: 'Configurações', rota: '/aluno/configuracoes', icone: '⚙' },
      ];
    }
    return [
      { rotulo: 'Avaliações', rota: '/professor/avaliacoes', icone: '✎' },
      { rotulo: 'Orientações', rota: '/professor/orientacoes', icone: '▤' },
      { rotulo: 'Turmas', rota: '/professor/turmas', icone: '🎓' },
      { rotulo: 'Configurações', rota: '/professor/configuracoes', icone: '⚙' },
    ];
  });

  ngOnInit(): void {
    if (this.ehAluno()) {
      this.jornada.garantirTrilhaCarregada();
      this.gamificacao.garantirConquistasCarregadas();
    }
  }

  sair(): void {
    this.auth.sair();
    this.jornada.limpar();
    this.gamificacao.limpar();
    this.router.navigate(['/login']);
  }
}

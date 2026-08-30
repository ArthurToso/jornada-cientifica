import { ChangeDetectionStrategy, Component, OnInit, computed, inject } from '@angular/core';
import { Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';

import { AuthService } from '../../nucleo/auth/auth-service';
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
 * O XP vem do signal de JornadaService, alimentado por GET /api/jornada. O shell
 * so garante que a trilha esteja carregada uma vez; quem muda o progresso (envio
 * de submissao) manda recarregar.
 */
@Component({
  selector: 'jc-shell',
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  templateUrl: './shell.html',
  styleUrl: './shell.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class Shell implements OnInit {
  private readonly auth = inject(AuthService);
  private readonly jornada = inject(JornadaService);
  private readonly router = inject(Router);

  readonly usuario = this.auth.usuario;
  readonly ehAluno = computed(() => this.auth.papel() === 'ALUNO');

  readonly papelPorExtenso = computed(() => {
    if (this.auth.papel() === 'PROFESSOR') {
      return 'Professor';
    }
    return 'Aluno pesquisador';
  });

  readonly xpTotal = computed(() => this.jornada.trilha()?.xpTotal ?? null);

  readonly itens = computed<ItemDeMenu[]>(() => {
    if (this.ehAluno()) {
      return [{ rotulo: 'Dashboard', rota: '/aluno/dashboard', icone: '▦' }];
    }
    return [
      { rotulo: 'Avaliações', rota: '/professor/avaliacoes', icone: '✎' },
      { rotulo: 'Orientações', rota: '/professor/orientacoes', icone: '▤' },
    ];
  });

  ngOnInit(): void {
    if (this.ehAluno()) {
      this.jornada.garantirTrilhaCarregada();
    }
  }

  sair(): void {
    this.auth.sair();
    this.jornada.limpar();
    this.router.navigate(['/login']);
  }
}

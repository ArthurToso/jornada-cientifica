import { ChangeDetectionStrategy, Component, inject } from '@angular/core';
import { Router } from '@angular/router';

import { Botao } from '../../../compartilhado/botao/botao';
import { SeletorTema } from '../../../compartilhado/seletor-tema/seletor-tema';
import { AuthService } from '../../../nucleo/auth/auth-service';
import { JornadaService } from '../../../nucleo/jornada-service';
import { GamificacaoService } from '../../../nucleo/gamificacao-service';
import { Icone } from '../../../compartilhado/icone/icone';

/**
 * A tradução do 409 `ALUNO_SEM_TURMA` (ADR-006, seção 5).
 *
 * Desde que a jornada exige matrícula ativa, um aluno recém-cadastrado batia no erro
 * genérico do interceptor — uma faixa vermelha que não dizia o que fazer. Esta tela é
 * a dívida que o ADR registrou na seção 6.
 *
 * FORA DO SHELL, de propósito. O Shell do aluno carrega a trilha e as conquistas ao
 * abrir, e as duas chamadas respondem 409 para quem está sem turma — dentro dele,
 * esta página dispararia o mesmo erro que veio explicar, e o menu lateral ficaria
 * preso em "carregando XP…". Por isso ela é uma rota de página inteira, como o login,
 * ainda assim protegida por `exigePapel('ALUNO')`.
 */
@Component({
  selector: 'jc-sem-turma',
  imports: [Botao, SeletorTema, Icone],
  templateUrl: './sem-turma.html',
  styleUrl: './sem-turma.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class SemTurma {
  private readonly auth = inject(AuthService);
  private readonly jornada = inject(JornadaService);
  private readonly gamificacao = inject(GamificacaoService);
  private readonly router = inject(Router);

  readonly usuario = this.auth.usuario;

  /**
   * O professor matricula em outro computador, então a única saída daqui é tentar de
   * novo. Se já houver matrícula, a trilha responde 200 e o aluno entra; se não, o
   * interceptor traz de volta para cá.
   */
  tentarDeNovo(): void {
    this.jornada.limpar();
    this.gamificacao.limpar();
    this.router.navigate(['/aluno/dashboard']);
  }

  sair(): void {
    this.auth.sair();
    this.jornada.limpar();
    this.gamificacao.limpar();
    this.router.navigate(['/login']);
  }
}

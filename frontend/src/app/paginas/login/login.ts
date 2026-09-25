import { ChangeDetectionStrategy, Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';

import { AuthService } from '../../nucleo/auth/auth-service';
import { Botao } from '../../compartilhado/botao/botao';
import { CampoLinha } from '../../compartilhado/campo-linha/campo-linha';
import { CampoSenha } from '../../compartilhado/campo-senha/campo-senha';
import { SeletorTema } from '../../compartilhado/seletor-tema/seletor-tema';
import { Aviso } from '../../compartilhado/aviso/aviso';
import { Icone } from '../../compartilhado/icone/icone';
import { imagemDaMedalha } from '../aluno/medalha-da-fase';

@Component({
  selector: 'jc-login',
  imports: [FormsModule, RouterLink, Botao, SeletorTema, CampoLinha, CampoSenha, Aviso, Icone],
  templateUrl: './login.html',
  styleUrl: './login.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class Login implements OnInit {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  private readonly rota = inject(ActivatedRoute);

  readonly email = signal('');
  readonly senha = signal('');
  readonly enviando = signal(false);
  readonly erro = signal<string | null>(null);
  readonly sessaoExpirou = signal(false);
  readonly senhaAlterada = signal(false);

  /*
   * A fileira de medalhas acima do card e decoracao: as cinco imagens que existem em
   * frontend/public. Nao vem do banco porque o login acontece antes de qualquer
   * chamada autenticada, e a arte da medalha nao e conteudo pedagogico (RNF14 vale
   * para nome, texto e quantidade de fases, que o login nao mostra).
   */
  readonly ordensDasMedalhas = [1, 2, 3, 4, 5];
  readonly imagemDaMedalha = imagemDaMedalha;

  ngOnInit(): void {
    this.sessaoExpirou.set(this.rota.snapshot.queryParamMap.get('expirou') === 'true');
    // Chega de /aluno/configuracoes depois da troca de senha: a sessao antiga foi
    // derrubada de proposito, e sem este aviso a volta ao login pareceria um erro.
    this.senhaAlterada.set(this.rota.snapshot.queryParamMap.get('senhaAlterada') === 'true');
  }

  entrar(): void {
    if (this.email().trim() === '' || this.senha() === '') {
      this.erro.set('Informe e-mail institucional e senha.');
      return;
    }

    this.enviando.set(true);
    this.erro.set(null);

    this.auth.entrar(this.email().trim(), this.senha()).subscribe({
      next: () => {
        this.enviando.set(false);
        this.router.navigateByUrl(this.auth.rotaInicial());
      },
      error: (erro: unknown) => {
        this.enviando.set(false);
        this.erro.set(mensagemDeErro(erro));
      },
    });
  }
}

function mensagemDeErro(erro: unknown): string {
  if (erro instanceof HttpErrorResponse && erro.status === 401) {
    return 'E-mail ou senha inválidos.';
  }
  if (erro instanceof HttpErrorResponse && erro.status === 0) {
    return 'Não foi possível falar com o servidor. A API está no ar?';
  }
  return 'Não foi possível entrar. Tente novamente.';
}

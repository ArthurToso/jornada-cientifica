import { ChangeDetectionStrategy, Component, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';

import { AuthService } from '../../nucleo/auth/auth-service';
import { Botao } from '../../compartilhado/botao/botao';

/** Mesmo minimo exigido pelo backend em CadastroRequest. */
const MINIMO_SENHA = 8;

/**
 * Tela publica "Crie sua conta" (docs/prototipos/tela_cadastro.png).
 *
 * As mensagens de erro de cada campo so aparecem depois da primeira tentativa de envio
 * (`tentouEnviar`). Marcar o formulario inteiro de vermelho enquanto a pessoa ainda esta
 * digitando o primeiro campo e ruido, nao ajuda.
 *
 * A confirmacao de senha e validada so aqui: o backend recebe uma senha so, porque quem
 * conhece os dois campos digitados e esta tela.
 */
@Component({
  selector: 'jc-cadastro',
  imports: [FormsModule, RouterLink, Botao],
  templateUrl: './cadastro.html',
  styleUrl: './cadastro.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class Cadastro {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  readonly nomeCompleto = signal('');
  readonly email = signal('');
  readonly senha = signal('');
  readonly confirmacaoSenha = signal('');

  readonly senhaVisivel = signal(false);
  readonly confirmacaoVisivel = signal(false);

  readonly enviando = signal(false);
  readonly erro = signal<string | null>(null);
  readonly tentouEnviar = signal(false);

  readonly erroNome = computed<string | null>(() => {
    if (this.nomeCompleto().trim() === '') {
      return 'Informe seu nome completo.';
    }
    return null;
  });

  readonly erroEmail = computed<string | null>(() => {
    const valor: string = this.email().trim();
    if (valor === '') {
      return 'Informe seu e-mail institucional.';
    }
    if (!pareceUmEmail(valor)) {
      return 'E-mail inválido.';
    }
    return null;
  });

  readonly erroSenha = computed<string | null>(() => {
    if (this.senha().length < MINIMO_SENHA) {
      return `A senha precisa ter pelo menos ${MINIMO_SENHA} caracteres.`;
    }
    return null;
  });

  readonly erroConfirmacao = computed<string | null>(() => {
    if (this.confirmacaoSenha() === '') {
      return 'Repita a senha.';
    }
    if (this.confirmacaoSenha() !== this.senha()) {
      return 'As senhas não conferem.';
    }
    return null;
  });

  readonly formularioValido = computed<boolean>(
    () =>
      this.erroNome() === null &&
      this.erroEmail() === null &&
      this.erroSenha() === null &&
      this.erroConfirmacao() === null,
  );

  /*
   * O tipo do input sai daqui, e nao de um `?:` no template, porque a regra de estilo
   * do projeto pede expressao simples no HTML. Trocar entre 'password' e 'text' e o
   * que faz o olho de "mostrar senha" funcionar.
   */
  readonly tipoCampoSenha = computed<'text' | 'password'>(() => {
    if (this.senhaVisivel()) {
      return 'text';
    }
    return 'password';
  });

  readonly tipoCampoConfirmacao = computed<'text' | 'password'>(() => {
    if (this.confirmacaoVisivel()) {
      return 'text';
    }
    return 'password';
  });

  readonly rotuloOlhoSenha = computed<string>(() => {
    if (this.senhaVisivel()) {
      return 'Ocultar senha';
    }
    return 'Mostrar senha';
  });

  readonly rotuloOlhoConfirmacao = computed<string>(() => {
    if (this.confirmacaoVisivel()) {
      return 'Ocultar senha';
    }
    return 'Mostrar senha';
  });

  alternarSenha(): void {
    this.senhaVisivel.set(!this.senhaVisivel());
  }

  alternarConfirmacao(): void {
    this.confirmacaoVisivel.set(!this.confirmacaoVisivel());
  }

  criarConta(): void {
    // Trava de reentrada: enquanto uma chamada esta em voo, um segundo envio
    // (duplo clique, Enter repetido) criaria a conta e receberia 409 na sequencia.
    if (this.enviando()) {
      return;
    }

    this.tentouEnviar.set(true);
    this.erro.set(null);

    if (!this.formularioValido()) {
      return;
    }

    this.enviando.set(true);

    this.auth.cadastrar(this.nomeCompleto().trim(), this.email().trim(), this.senha()).subscribe({
      next: () => {
        this.enviando.set(false);
        // A conta ja nasce autenticada, entao vamos direto para a jornada.
        this.router.navigateByUrl(this.auth.rotaInicial());
      },
      error: (erro: unknown) => {
        this.enviando.set(false);
        this.erro.set(mensagemDeErro(erro));
      },
    });
  }
}

/**
 * Checagem de formato suficiente para avisar cedo o erro de digitacao. Quem valida
 * o e-mail de verdade e o @Email do backend — nao ha regex confiavel para RFC 5322.
 */
function pareceUmEmail(valor: string): boolean {
  return /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(valor);
}

function mensagemDeErro(erro: unknown): string {
  if (erro instanceof HttpErrorResponse && erro.status === 409) {
    return 'Já existe uma conta com este e-mail institucional.';
  }
  if (erro instanceof HttpErrorResponse && erro.status === 400) {
    return 'Confira os dados informados e tente novamente.';
  }
  if (erro instanceof HttpErrorResponse && erro.status === 0) {
    return 'Não foi possível falar com o servidor. A API está no ar?';
  }
  return 'Não foi possível criar sua conta. Tente novamente.';
}

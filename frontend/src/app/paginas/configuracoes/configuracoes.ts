import { ChangeDetectionStrategy, Component, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';

import { AuthService } from '../../nucleo/auth/auth-service';
import { Botao } from '../../compartilhado/botao/botao';
import { CampoSenha } from '../../compartilhado/campo-senha/campo-senha';
import { Cartao } from '../../compartilhado/cartao/cartao';
import { Aviso } from '../../compartilhado/aviso/aviso';
import { CabecalhoTela } from '../../compartilhado/cabecalho-tela/cabecalho-tela';
import { WhatsappDoProfessor } from './whatsapp-do-professor/whatsapp-do-professor';
import { FotoDePerfil } from './foto-de-perfil/foto-de-perfil';
import { PerfilAcademicoService } from '../../nucleo/perfil-academico-service';

/** Mesmo minimo exigido pelo backend em AlterarSenhaRequest. */
const MINIMO_SENHA = 8;

/**
 * Configuracoes da conta. RF59 (alterar a senha), RF83 (WhatsApp do professor).
 *
 * A mesma tela atende aluno e professor: ela esta pendurada em /aluno/configuracoes e
 * /professor/configuracoes, e o guard de papel continua morando na rota-mae de cada um.
 *
 * Nome e e-mail aparecem so para leitura — o e-mail institucional nao muda, e editar o
 * nome e outro requisito, ainda nao implementado.
 *
 * As mensagens de erro de cada campo so aparecem depois da primeira tentativa de envio
 * (`tentouEnviar`), como no cadastro: marcar o formulario de vermelho enquanto a pessoa
 * ainda esta digitando o primeiro campo e ruido.
 */
@Component({
  selector: 'jc-configuracoes',
  imports: [Cartao, Botao, CampoSenha, Aviso, CabecalhoTela, FotoDePerfil, WhatsappDoProfessor],
  templateUrl: './configuracoes.html',
  styleUrl: './configuracoes.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class Configuracoes {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  private readonly perfilAcademico = inject(PerfilAcademicoService);

  readonly usuario = this.auth.usuario;

  readonly senhaAtual = signal('');
  readonly novaSenha = signal('');
  readonly confirmacaoSenha = signal('');

  readonly enviando = signal(false);
  readonly erro = signal<string | null>(null);
  readonly tentouEnviar = signal(false);
  readonly curso = signal('');
  readonly universidade = signal('');
  readonly salvandoPerfil = signal(false);
  readonly erroPerfil = signal<string | null>(null);

  readonly erroSenhaAtual = computed<string | null>(() => {
    if (this.senhaAtual() === '') {
      return 'Informe sua senha atual.';
    }
    return null;
  });

  readonly erroNovaSenha = computed<string | null>(() => {
    if (this.novaSenha().length < MINIMO_SENHA) {
      return `A nova senha precisa ter pelo menos ${MINIMO_SENHA} caracteres.`;
    }
    return null;
  });

  /**
   * A confirmacao e validada so aqui: o servidor recebe uma senha nova so, porque quem
   * conhece os dois campos digitados e esta tela (mesmo argumento do cadastro).
   */
  readonly erroConfirmacao = computed<string | null>(() => {
    if (this.confirmacaoSenha() === '') {
      return 'Repita a nova senha.';
    }
    if (this.confirmacaoSenha() !== this.novaSenha()) {
      return 'As senhas não conferem.';
    }
    return null;
  });

  readonly formularioValido = computed<boolean>(
    () =>
      this.erroSenhaAtual() === null &&
      this.erroNovaSenha() === null &&
      this.erroConfirmacao() === null,
  );

  constructor() {
    if (this.usuario()?.papel === 'ALUNO') {
      this.perfilAcademico.obter().subscribe({
        next: (perfil) => {
          this.curso.set(perfil.curso ?? '');
          this.universidade.set(perfil.universidade ?? '');
        },
        error: () => this.erroPerfil.set('Não foi possível carregar seu perfil acadêmico.'),
      });
    }
  }

  salvarPerfilAcademico(): void {
    if (this.curso().trim() === '' || this.universidade().trim() === '' || this.salvandoPerfil()) {
      return;
    }
    this.salvandoPerfil.set(true);
    this.erroPerfil.set(null);
    this.perfilAcademico.salvar(this.curso().trim(), this.universidade().trim()).subscribe({
      next: (perfil) => {
        this.curso.set(perfil.curso ?? '');
        this.universidade.set(perfil.universidade ?? '');
        this.salvandoPerfil.set(false);
      },
      error: () => {
        this.salvandoPerfil.set(false);
        this.erroPerfil.set('Não foi possível salvar seu perfil acadêmico.');
      },
    });
  }

  alterarSenha(): void {
    // Trava de reentrada: com a chamada em voo, um segundo envio trocaria a senha e o
    // segundo pedido chegaria com a senha atual ja vencida.
    if (this.enviando()) {
      return;
    }

    this.tentouEnviar.set(true);
    this.erro.set(null);

    if (!this.formularioValido()) {
      return;
    }

    this.enviando.set(true);

    this.auth.alterarSenha(this.senhaAtual(), this.novaSenha()).subscribe({
      next: () => {
        this.enviando.set(false);
        // A sessao cai de proposito: o usuario acabou de trocar a credencial com que
        // entrou, e entrar de novo com a senha nova e a confirmacao de que deu certo.
        // Isso NAO invalida o token antigo no servidor — nao ha revogacao no projeto.
        this.auth.sair();
        this.router.navigate(['/login'], { queryParams: { senhaAlterada: true } });
      },
      error: (erro: unknown) => {
        this.enviando.set(false);
        this.erro.set(mensagemDeErro(erro));
      },
    });
  }
}

function mensagemDeErro(erro: unknown): string {
  // O backend responde RFC 7807 (ProblemDetail): `detail` traz a mensagem de negocio,
  // por exemplo a senha atual que nao confere.
  if (erro instanceof HttpErrorResponse && typeof erro.error?.detail === 'string') {
    return erro.error.detail;
  }
  if (erro instanceof HttpErrorResponse && erro.status === 0) {
    return 'Não foi possível falar com o servidor. A API está no ar?';
  }
  return 'Não foi possível alterar sua senha. Tente novamente.';
}

import { ChangeDetectionStrategy, Component, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';

import { AuthService } from '../../nucleo/auth/auth-service';
import { Botao } from '../../compartilhado/botao/botao';
import { CampoLinha } from '../../compartilhado/campo-linha/campo-linha';
import { CampoSenha } from '../../compartilhado/campo-senha/campo-senha';
import { SeletorTema } from '../../compartilhado/seletor-tema/seletor-tema';
import { Icone } from '../../compartilhado/icone/icone';
import { Aviso } from '../../compartilhado/aviso/aviso';
import { imagemDaMedalha } from '../aluno/medalha-da-fase';

/** Posicao de uma medalha na arte do cadastro, em % da caixa de 700x480 do canvas. */
interface MedalhaNaArte {
  ordem: number;
  esquerda: number;
  topo: number;
  largura: number;
}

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
  imports: [FormsModule, RouterLink, Botao, CampoLinha, CampoSenha, SeletorTema, Icone, Aviso],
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

  readonly enviando = signal(false);
  readonly erro = signal<string | null>(null);

  /*
   * As cinco medalhas em arco, nas posicoes do canvas (px convertidos para % da caixa
   * de 700x480, para a arte encolher inteira). Decoracao da tela publica: o cadastro
   * acontece antes de qualquer chamada autenticada, entao as fases do banco nao estao
   * disponiveis aqui, e as imagens sao as cinco que existem em frontend/public.
   */
  readonly medalhas: MedalhaNaArte[] = [
    { ordem: 1, esquerda: (70 / 700) * 100, topo: (330 / 480) * 100, largura: (96 / 700) * 100 },
    { ordem: 2, esquerda: (190 / 700) * 100, topo: (200 / 480) * 100, largura: (104 / 700) * 100 },
    { ordem: 3, esquerda: (340 / 700) * 100, topo: (130 / 480) * 100, largura: (112 / 700) * 100 },
    { ordem: 4, esquerda: (490 / 700) * 100, topo: (180 / 480) * 100, largura: (104 / 700) * 100 },
    { ordem: 5, esquerda: (560 / 700) * 100, topo: (320 / 480) * 100, largura: (120 / 700) * 100 },
  ];
  readonly imagemDaMedalha = imagemDaMedalha;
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

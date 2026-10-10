import { HttpErrorResponse } from '@angular/common/http';
import { ChangeDetectionStrategy, Component, OnInit, computed, inject, signal } from '@angular/core';
import { Router, RouterLink } from '@angular/router';

import { Aviso } from '../../compartilhado/aviso/aviso';
import { Botao } from '../../compartilhado/botao/botao';
import { CabecalhoTela } from '../../compartilhado/cabecalho-tela/cabecalho-tela';
import { Icone } from '../../compartilhado/icone/icone';
import { tempoDecorrido } from '../../compartilhado/tempo-decorrido';
import { Vazio } from '../../compartilhado/vazio/vazio';
import { AuthService } from '../../nucleo/auth/auth-service';
import { ComunidadeService } from '../../nucleo/comunidade-service';
import { PostagemResumo } from '../../nucleo/modelos';
import { rotaDaComunidade } from './rota-da-comunidade';

/** Lista do forum da Comunidade, mais recente primeiro. RF43. Aluno e professor. */
@Component({
  selector: 'jc-comunidade',
  imports: [Aviso, Botao, CabecalhoTela, Icone, RouterLink, Vazio],
  templateUrl: './comunidade.html',
  styleUrl: './comunidade.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class Comunidade implements OnInit {
  private readonly api = inject(ComunidadeService);
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  readonly base = computed(() => rotaDaComunidade(this.auth.papel()));
  readonly postagens = signal<PostagemResumo[]>([]);
  readonly carregando = signal(true);
  readonly erro = signal<string | null>(null);

  ngOnInit(): void {
    this.api.listar().subscribe({
      next: (postagens) => {
        this.postagens.set(postagens);
        this.carregando.set(false);
      },
      error: (erro: unknown) => {
        this.erro.set(mensagemDeErro(erro));
        this.carregando.set(false);
      },
    });
  }

  novaPostagem(): void {
    this.router.navigate([this.base(), 'nova']);
  }

  quando(postagem: PostagemResumo): string {
    return tempoDecorrido(postagem.publicadaEm);
  }
}

function mensagemDeErro(erro: unknown): string {
  if (erro instanceof HttpErrorResponse && typeof erro.error?.detail === 'string') {
    return erro.error.detail;
  }
  return 'Não foi possível carregar as postagens.';
}

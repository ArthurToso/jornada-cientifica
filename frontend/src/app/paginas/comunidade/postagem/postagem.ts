import { HttpErrorResponse } from '@angular/common/http';
import { ChangeDetectionStrategy, Component, OnInit, computed, inject, signal } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';

import { Aviso } from '../../../compartilhado/aviso/aviso';
import { Botao } from '../../../compartilhado/botao/botao';
import { CabecalhoTela } from '../../../compartilhado/cabecalho-tela/cabecalho-tela';
import { Cartao } from '../../../compartilhado/cartao/cartao';
import { Modal } from '../../../compartilhado/modal/modal';
import { tempoDecorrido } from '../../../compartilhado/tempo-decorrido';
import { VisualizadorRico } from '../../../compartilhado/visualizador-rico/visualizador-rico';
import { AuthService } from '../../../nucleo/auth/auth-service';
import { ComunidadeService } from '../../../nucleo/comunidade-service';
import { Postagem as PostagemDaComunidade } from '../../../nucleo/modelos';
import { rotaDaComunidade } from '../rota-da-comunidade';
import { ComentariosDaPostagem } from './comentarios/comentarios-da-postagem';

/** A postagem aberta, com o conteudo completo (RF44) e os comentarios (RF45). */
@Component({
  selector: 'jc-postagem',
  imports: [Aviso, Botao, CabecalhoTela, Cartao, ComentariosDaPostagem, Modal, VisualizadorRico],
  templateUrl: './postagem.html',
  styleUrl: './postagem.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class Postagem implements OnInit {
  private readonly api = inject(ComunidadeService);
  private readonly auth = inject(AuthService);

  private readonly rota = inject(ActivatedRoute);
  private readonly router = inject(Router);

  readonly base = computed(() => rotaDaComunidade(this.auth.papel()));
  readonly postagem = signal<PostagemDaComunidade | null>(null);
  readonly erro = signal<string | null>(null);
  readonly confirmandoExclusao = signal(false);
  readonly fixando = signal(false);
  readonly excluindo = signal(false);

  readonly quando = computed(() => {
    const postagem = this.postagem();
    if (postagem === null) {
      return '';
    }
    return tempoDecorrido(postagem.publicadaEm);
  });

  ngOnInit(): void {
    const postagemId = this.rota.snapshot.paramMap.get('postagemId');
    if (postagemId === null) {
      this.erro.set('Esta postagem não existe.');
      return;
    }
    this.api.obter(postagemId).subscribe({
      next: (postagem) => this.postagem.set(postagem),
      error: (erro: unknown) => this.erro.set(mensagemDeErro(erro)),
    });
  }

  /** RF61. Fixa ou desafixa e troca a postagem pela resposta do servidor. */
  alternarFixacao(): void {
    const postagem = this.postagem();
    if (postagem === null) {
      return;
    }
    const fixar = !postagem.fixada;
    this.fixando.set(true);
    this.erro.set(null);
    this.api.definirFixacao(postagem.id, fixar).subscribe({
      next: (atualizada) => {
        this.postagem.set(atualizada);
        this.fixando.set(false);
      },
      error: () => {
        this.fixando.set(false);
        this.erro.set('Não foi possível mudar a fixação da postagem.');
      },
    });
  }

  /** RF46 (autor), RF47 (professor). Depois de excluir, volta para o forum. */
  excluir(): void {
    const postagem = this.postagem();
    if (postagem === null) {
      return;
    }
    this.excluindo.set(true);
    this.api.excluirPostagem(postagem.id).subscribe({
      next: () => this.router.navigate([this.base()]),
      error: (erro: unknown) => {
        this.confirmandoExclusao.set(false);
        this.excluindo.set(false);
        this.erro.set(mensagemDeErroAoExcluir(erro));
      },
    });
  }
}

function mensagemDeErroAoExcluir(erro: unknown): string {
  if (erro instanceof HttpErrorResponse && erro.status === 403) {
    return 'Só o autor ou um professor pode excluir esta postagem.';
  }
  if (erro instanceof HttpErrorResponse && erro.status === 404) {
    return 'Esta postagem já foi excluída.';
  }
  return 'Não foi possível excluir a postagem.';
}

function mensagemDeErro(erro: unknown): string {
  if (erro instanceof HttpErrorResponse && erro.status === 404) {
    return 'Esta postagem não existe.';
  }
  if (erro instanceof HttpErrorResponse && typeof erro.error?.detail === 'string') {
    return erro.error.detail;
  }
  return 'Não foi possível abrir a postagem.';
}

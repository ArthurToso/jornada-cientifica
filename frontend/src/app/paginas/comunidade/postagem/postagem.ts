import { HttpErrorResponse } from '@angular/common/http';
import { ChangeDetectionStrategy, Component, OnInit, computed, inject, signal } from '@angular/core';
import { ActivatedRoute } from '@angular/router';

import { Aviso } from '../../../compartilhado/aviso/aviso';
import { CabecalhoTela } from '../../../compartilhado/cabecalho-tela/cabecalho-tela';
import { Cartao } from '../../../compartilhado/cartao/cartao';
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
  imports: [Aviso, CabecalhoTela, Cartao, ComentariosDaPostagem, VisualizadorRico],
  templateUrl: './postagem.html',
  styleUrl: './postagem.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class Postagem implements OnInit {
  private readonly api = inject(ComunidadeService);
  private readonly auth = inject(AuthService);

  private readonly rota = inject(ActivatedRoute);

  readonly base = computed(() => rotaDaComunidade(this.auth.papel()));
  readonly postagem = signal<PostagemDaComunidade | null>(null);
  readonly erro = signal<string | null>(null);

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

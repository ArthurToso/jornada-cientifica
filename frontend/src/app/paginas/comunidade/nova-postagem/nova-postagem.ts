import { HttpErrorResponse } from '@angular/common/http';
import { ChangeDetectionStrategy, Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';

import { Aviso } from '../../../compartilhado/aviso/aviso';
import { Botao } from '../../../compartilhado/botao/botao';
import { CabecalhoTela } from '../../../compartilhado/cabecalho-tela/cabecalho-tela';
import { CampoLinha } from '../../../compartilhado/campo-linha/campo-linha';
import { Cartao } from '../../../compartilhado/cartao/cartao';
import { EditorRico } from '../../../compartilhado/editor-rico/editor-rico';
import { AuthService } from '../../../nucleo/auth/auth-service';
import { ComunidadeService } from '../../../nucleo/comunidade-service';
import { FaseResumo } from '../../../nucleo/modelos';
import { rotaDaComunidade } from '../rota-da-comunidade';

/** Mesmo limite de com_postagem.titulo e de Postagem.TAMANHO_MAXIMO_DO_TITULO. */
const TAMANHO_MAXIMO_DO_TITULO = 200;

/** RF63. Mesmo limite de ConteudoDaPostagem.LIMITE_DE_PALAVRAS no backend. */
const LIMITE_DE_PALAVRAS = 5000;

/** Cria uma postagem com titulo, fase relacionada e conteudo. RF42. */
@Component({
  selector: 'jc-nova-postagem',
  imports: [Aviso, Botao, CabecalhoTela, CampoLinha, Cartao, EditorRico, FormsModule],
  templateUrl: './nova-postagem.html',
  styleUrl: './nova-postagem.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class NovaPostagem implements OnInit {
  private readonly api = inject(ComunidadeService);
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  readonly tamanhoMaximoDoTitulo = TAMANHO_MAXIMO_DO_TITULO;
  readonly limiteDePalavras = LIMITE_DE_PALAVRAS;
  readonly base = computed(() => rotaDaComunidade(this.auth.papel()));
  readonly fases = signal<FaseResumo[]>([]);
  readonly titulo = signal('');
  readonly faseId = signal('');
  /** O Delta do editor, como string JSON (ADR-004). */
  readonly conteudo = signal('');
  /**
   * Palavras do texto escrito, nao do JSON (contarPalavras, a mesma regra do servidor).
   * Zero palavras e editor vazio; acima de 5.000 o servidor recusa (RF63).
   */
  readonly palavras = signal(0);
  readonly publicando = signal(false);
  readonly erro = signal<string | null>(null);

  readonly podePublicar = computed(() => {
    const temTitulo = this.titulo().trim().length > 0;
    const temFase = this.faseId() !== '';
    const temTexto = this.palavras() > 0;
    const cabeNoLimite = this.palavras() <= this.limiteDePalavras;
    return temTitulo && temFase && temTexto && cabeNoLimite && !this.publicando();
  });

  ngOnInit(): void {
    this.api.fases().subscribe({
      next: (fases) => this.fases.set(fases),
      error: (erro: unknown) => this.erro.set(mensagemDeErro(erro, 'Não foi possível carregar as fases.')),
    });
  }

  aoEscolherFase(evento: Event): void {
    const seletor = evento.target as HTMLSelectElement;
    this.faseId.set(seletor.value);
  }

  publicar(): void {
    if (!this.podePublicar()) {
      return;
    }
    this.publicando.set(true);
    this.erro.set(null);
    this.api.publicar({ titulo: this.titulo().trim(), faseId: this.faseId(), conteudo: this.conteudo() }).subscribe({
      next: (postagem) => this.router.navigate([this.base(), postagem.id]),
      error: (erro: unknown) => {
        this.erro.set(mensagemDeErro(erro, 'Não foi possível publicar a postagem.'));
        this.publicando.set(false);
      },
    });
  }
}

function mensagemDeErro(erro: unknown, padrao: string): string {
  if (erro instanceof HttpErrorResponse && typeof erro.error?.detail === 'string') {
    return erro.error.detail;
  }
  return padrao;
}

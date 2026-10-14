import { HttpErrorResponse } from '@angular/common/http';
import { ChangeDetectionStrategy, Component, OnInit, computed, inject, input, signal } from '@angular/core';

import { Aviso } from '../../../../compartilhado/aviso/aviso';
import { Botao } from '../../../../compartilhado/botao/botao';
import { CampoTexto } from '../../../../compartilhado/campo-texto/campo-texto';
import { tempoDecorrido } from '../../../../compartilhado/tempo-decorrido';
import { ComunidadeService } from '../../../../nucleo/comunidade-service';
import { ComentarioDaPostagem } from '../../../../nucleo/modelos';

/** RF64. Mesmo limite de Comentario.TAMANHO_MAXIMO e da coluna com_comentario.conteudo. */
const TAMANHO_MAXIMO_DO_COMENTARIO = 500;

/**
 * Comentarios de uma postagem: a lista, do mais antigo para o mais recente, e o campo
 * para comentar no fim. RF45, RF64, RF65.
 *
 * Componente proprio, e nao parte da tela da postagem, porque tem ciclo proprio: busca a
 * sua lista ao nascer (a tela so o desenha depois que a postagem abriu) e acrescenta o
 * comentario novo sem recarregar nada.
 */
@Component({
  selector: 'jc-comentarios-da-postagem',
  imports: [Aviso, Botao, CampoTexto],
  templateUrl: './comentarios-da-postagem.html',
  styleUrl: './comentarios-da-postagem.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ComentariosDaPostagem implements OnInit {
  private readonly api = inject(ComunidadeService);

  readonly postagemId = input.required<string>();

  readonly tamanhoMaximo = TAMANHO_MAXIMO_DO_COMENTARIO;
  readonly comentarios = signal<ComentarioDaPostagem[]>([]);
  readonly carregando = signal(true);
  readonly texto = signal('');
  readonly enviando = signal(false);
  readonly erro = signal<string | null>(null);

  /**
   * Mesma conta do contador do jc-campo-texto e do Comentario.comentar no servidor:
   * caracteres sem os espacos das pontas. Se as tres discordassem, o botao liberaria um
   * envio que o servidor recusa.
   */
  readonly podeComentar = computed(() => {
    const tamanho = this.texto().trim().length;
    const temTexto = tamanho > 0;
    const cabe = tamanho <= this.tamanhoMaximo;
    return temTexto && cabe && !this.enviando();
  });

  ngOnInit(): void {
    this.api.comentarios(this.postagemId()).subscribe({
      next: (comentarios) => {
        this.comentarios.set(comentarios);
        this.carregando.set(false);
      },
      error: (erro: unknown) => {
        this.erro.set(mensagemDeErro(erro, 'Não foi possível carregar os comentários.'));
        this.carregando.set(false);
      },
    });
  }

  comentar(): void {
    if (!this.podeComentar()) {
      return;
    }
    this.enviando.set(true);
    this.erro.set(null);
    this.api.comentar(this.postagemId(), this.texto().trim()).subscribe({
      next: (comentario) => {
        // O mais recente vai para o fim: a lista e do mais antigo para o mais recente.
        this.comentarios.update((atuais) => [...atuais, comentario]);
        this.texto.set('');
        this.enviando.set(false);
      },
      error: (erro: unknown) => {
        this.erro.set(mensagemDeErro(erro, 'Não foi possível enviar o comentário.'));
        this.enviando.set(false);
      },
    });
  }

  quando(comentario: ComentarioDaPostagem): string {
    return tempoDecorrido(comentario.publicadoEm);
  }
}

function mensagemDeErro(erro: unknown, padrao: string): string {
  if (erro instanceof HttpErrorResponse && typeof erro.error?.detail === 'string') {
    return erro.error.detail;
  }
  return padrao;
}

import { ChangeDetectionStrategy, Component, computed, inject, input } from '@angular/core';

import { FotoDePerfilService } from '../../nucleo/foto-de-perfil-service';
import { iniciaisDoNome } from '../iniciais';

/** Turquesa para aluno, roxo para professor (design.md 6 e 8, cor por funcao). */
export type CorDoAvatar = 'aluno' | 'professor';

/**
 * Avatar redondo: a foto de perfil, quando a pessoa tem, ou as iniciais (JC0064, RF58).
 *
 * Busca a foto pelo id do usuario (FotoDePerfilService), que toda tela com avatar ja tem:
 * autor do comentario, professorId do parecer, aluno da turma, o proprio usuario.
 * Enquanto a foto carrega, e para quem nao tem, aparecem as iniciais.
 *
 * Sempre aria-hidden: o nome da pessoa ja esta escrito ao lado do avatar.
 */
@Component({
  selector: 'jc-avatar',
  templateUrl: './avatar.html',
  styleUrl: './avatar.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
  host: {
    'aria-hidden': 'true',
    '[class.jc-avatar--professor]': "cor() === 'professor'",
    '[style.width.px]': 'tamanho()',
    '[style.height.px]': 'tamanho()',
    '[style.font-size.px]': 'tamanhoDaLetra()',
  },
})
export class Avatar {
  private readonly fotos = inject(FotoDePerfilService);

  /** Nulo quando a tela ainda nao sabe de quem e: mostra so as iniciais. */
  readonly usuarioId = input<string | null>(null);
  readonly nome = input('');
  readonly cor = input<CorDoAvatar>('aluno');
  readonly tamanho = input(40);

  readonly iniciais = computed(() => iniciaisDoNome(this.nome()));

  /**
   * O que os avatares ja usavam antes deste componente: 14 px (--jc-texto-md) nos de
   * 40 px (conversa, turmas) e 18 px no de 48 px (menu). Acima disso, proporcional.
   */
  readonly tamanhoDaLetra = computed(() => {
    if (this.tamanho() <= 40) {
      return 14;
    }
    return Math.round(this.tamanho() * 0.375);
  });

  /**
   * A primeira leitura de foto(id) dispara o download; as seguintes so leem o cache.
   * O signal da foto e escrito depois, quando a resposta chega, fora deste computed.
   */
  readonly url = computed(() => {
    const id = this.usuarioId();
    if (id === null) {
      return null;
    }
    const foto = this.fotos.foto(id)();
    if (typeof foto === 'string') {
      return foto;
    }
    return null;
  });
}

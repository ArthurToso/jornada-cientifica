import { HttpErrorResponse } from '@angular/common/http';
import { ChangeDetectionStrategy, Component, ElementRef, computed, inject, signal, viewChild } from '@angular/core';

import { Avatar, CorDoAvatar } from '../../../compartilhado/avatar/avatar';
import { Aviso } from '../../../compartilhado/aviso/aviso';
import { Botao } from '../../../compartilhado/botao/botao';
import { Cartao } from '../../../compartilhado/cartao/cartao';
import { Icone } from '../../../compartilhado/icone/icone';
import { AuthService } from '../../../nucleo/auth/auth-service';
import { FotoDePerfilService } from '../../../nucleo/foto-de-perfil-service';

/** Mesmo limite de ArquivoService.TAMANHO_MAXIMO_DA_FOTO no backend. */
const TAMANHO_MAXIMO = 2 * 1024 * 1024;
const TIPOS_ACEITOS = ['image/png', 'image/jpeg'];

/**
 * Enviar, trocar e remover a propria foto de perfil (JC0064, RF58).
 *
 * A tela confere tipo e tamanho antes de enviar so para avisar mais rapido; quem decide
 * de verdade e o servidor, que olha os bytes do arquivo (AssinaturaDeImagem).
 */
@Component({
  selector: 'jc-foto-de-perfil',
  imports: [Avatar, Aviso, Botao, Cartao, Icone],
  templateUrl: './foto-de-perfil.html',
  styleUrl: './foto-de-perfil.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class FotoDePerfil {
  private readonly auth = inject(AuthService);
  private readonly fotos = inject(FotoDePerfilService);
  private readonly campoArquivo = viewChild<ElementRef<HTMLInputElement>>('campoArquivo');

  readonly usuario = this.auth.usuario;
  readonly enviando = signal(false);
  readonly erro = signal<string | null>(null);
  readonly sucesso = signal<string | null>(null);

  readonly cor = computed<CorDoAvatar>(() => {
    if (this.usuario()?.papel === 'PROFESSOR') {
      return 'professor';
    }
    return 'aluno';
  });

  /** So mostra "Remover foto" quando ha foto (o cache do servico ja sabe). */
  readonly temFoto = computed(() => {
    const usuario = this.usuario();
    if (usuario === null) {
      return false;
    }
    return typeof this.fotos.foto(usuario.id)() === 'string';
  });

  aoEscolherArquivo(evento: Event): void {
    const campo = evento.target as HTMLInputElement;
    const arquivo = campo.files?.item(0) ?? null;
    if (arquivo === null) {
      return;
    }
    this.enviar(arquivo);
  }

  enviar(arquivo: File): void {
    const usuario = this.usuario();
    if (usuario === null) {
      return;
    }
    this.erro.set(null);
    this.sucesso.set(null);
    if (!TIPOS_ACEITOS.includes(arquivo.type)) {
      this.erro.set('A foto precisa ser PNG ou JPEG.');
      this.limparCampo();
      return;
    }
    if (arquivo.size > TAMANHO_MAXIMO) {
      this.erro.set('A foto passa de 2 MB. Escolha uma imagem menor.');
      this.limparCampo();
      return;
    }
    this.enviando.set(true);
    this.fotos.trocar(usuario.id, arquivo).subscribe({
      next: () => {
        this.enviando.set(false);
        this.sucesso.set('Foto atualizada.');
        this.limparCampo();
      },
      error: (erro: unknown) => {
        this.enviando.set(false);
        this.erro.set(mensagemDeErro(erro, 'Não foi possível enviar a foto.'));
        this.limparCampo();
      },
    });
  }

  remover(): void {
    const usuario = this.usuario();
    if (usuario === null) {
      return;
    }
    this.erro.set(null);
    this.sucesso.set(null);
    this.enviando.set(true);
    this.fotos.remover(usuario.id).subscribe({
      next: () => {
        this.enviando.set(false);
        this.sucesso.set('Foto removida. Seu avatar volta a mostrar as iniciais.');
      },
      error: (erro: unknown) => {
        this.enviando.set(false);
        this.erro.set(mensagemDeErro(erro, 'Não foi possível remover a foto.'));
      },
    });
  }

  /** Sem isto, escolher o mesmo arquivo de novo nao dispararia o (change). */
  private limparCampo(): void {
    const campo = this.campoArquivo();
    if (campo !== undefined) {
      campo.nativeElement.value = '';
    }
  }
}

function mensagemDeErro(erro: unknown, padrao: string): string {
  if (erro instanceof HttpErrorResponse && typeof erro.error?.detail === 'string') {
    return erro.error.detail;
  }
  return padrao;
}

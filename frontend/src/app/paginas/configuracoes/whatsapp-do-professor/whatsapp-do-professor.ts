import { HttpErrorResponse } from '@angular/common/http';
import { ChangeDetectionStrategy, Component, OnInit, computed, inject, signal } from '@angular/core';

import { Aviso } from '../../../compartilhado/aviso/aviso';
import { Botao } from '../../../compartilhado/botao/botao';
import { CampoLinha } from '../../../compartilhado/campo-linha/campo-linha';
import { Cartao } from '../../../compartilhado/cartao/cartao';
import { WhatsappService } from '../../../nucleo/whatsapp-service';
import { mascararTelefone, telefoneValido } from '../telefone';

/**
 * O cartao do telefone de WhatsApp em Configuracoes, so para professor (RF83).
 *
 * Componente proprio da pagina, e nao parte de Configuracoes: tem ciclo de vida
 * separado (carrega o numero ao aparecer) e so existe para um dos papeis. Configuracoes
 * so decide se ele aparece.
 */
@Component({
  selector: 'jc-whatsapp-do-professor',
  imports: [Cartao, Botao, CampoLinha, Aviso],
  templateUrl: './whatsapp-do-professor.html',
  styleUrl: './whatsapp-do-professor.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class WhatsappDoProfessor implements OnInit {
  private readonly servico = inject(WhatsappService);

  /** O que esta no campo, ja mascarado. */
  readonly telefone = signal('');
  /** O que esta gravado no servidor, mascarado; vazio se nao ha. */
  readonly gravado = signal('');

  readonly carregando = signal(true);
  readonly salvando = signal(false);
  readonly erro = signal<string | null>(null);
  readonly sucesso = signal<string | null>(null);

  readonly podeSalvar = computed(
    () => telefoneValido(this.telefone()) && this.telefone() !== this.gravado() && !this.salvando(),
  );

  ngOnInit(): void {
    this.servico.obter().subscribe({
      next: (resposta) => {
        const mascarado = mascararTelefone(resposta.telefone ?? '');
        this.gravado.set(mascarado);
        this.telefone.set(mascarado);
        this.carregando.set(false);
      },
      error: () => {
        this.erro.set('Não foi possível carregar o seu telefone.');
        this.carregando.set(false);
      },
    });
  }

  /** Reaplica a mascara a cada tecla: o campo mostra sempre +55 (DD) 9XXXX-XXXX. */
  aoDigitar(texto: string): void {
    this.telefone.set(mascararTelefone(texto));
  }

  salvar(): void {
    if (!this.podeSalvar()) {
      return;
    }
    this.salvando.set(true);
    this.limparMensagens();
    this.servico.definir(this.telefone()).subscribe({
      next: (resposta) => {
        const mascarado = mascararTelefone(resposta.telefone ?? '');
        this.gravado.set(mascarado);
        this.telefone.set(mascarado);
        this.salvando.set(false);
        this.sucesso.set('Telefone salvo.');
      },
      error: (erro: unknown) => {
        this.salvando.set(false);
        this.erro.set(mensagemDeErro(erro, 'Não foi possível salvar o telefone.'));
      },
    });
  }

  remover(): void {
    this.salvando.set(true);
    this.limparMensagens();
    this.servico.remover().subscribe({
      next: () => {
        this.gravado.set('');
        this.telefone.set('');
        this.salvando.set(false);
        this.sucesso.set('Telefone removido. Os alunos vão combinar o resgate direto com você.');
      },
      error: (erro: unknown) => {
        this.salvando.set(false);
        this.erro.set(mensagemDeErro(erro, 'Não foi possível remover o telefone.'));
      },
    });
  }

  private limparMensagens(): void {
    this.erro.set(null);
    this.sucesso.set(null);
  }
}

function mensagemDeErro(erro: unknown, padrao: string): string {
  if (erro instanceof HttpErrorResponse && typeof erro.error?.detail === 'string') {
    return erro.error.detail;
  }
  return padrao;
}

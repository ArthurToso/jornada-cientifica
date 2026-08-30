import { HttpErrorResponse } from '@angular/common/http';
import { ChangeDetectionStrategy, Component, OnInit, computed, inject, signal } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { DatePipe } from '@angular/common';

import { BadgeEstado } from '../../../compartilhado/badge-estado/badge-estado';
import { Botao } from '../../../compartilhado/botao/botao';
import { CampoTexto } from '../../../compartilhado/campo-texto/campo-texto';
import { Cartao } from '../../../compartilhado/cartao/cartao';
import { AvaliacaoService } from '../../../nucleo/avaliacao-service';
import { DetalheAvaliacao } from '../../../nucleo/modelos';

/**
 * Parecer do professor sobre uma submissao. RF27, RF28.
 *
 * Comentario e obrigatorio quando o professor pede revisao — o aluno precisa
 * saber o que corrigir. Na aprovacao ele e opcional. A mesma regra e validada de
 * novo no servidor; a checagem aqui so evita a ida ate o backend.
 */
@Component({
  selector: 'jc-avaliar-submissao',
  imports: [Cartao, Botao, CampoTexto, BadgeEstado, DatePipe],
  templateUrl: './avaliar-submissao.html',
  styleUrl: './avaliar-submissao.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class AvaliarSubmissao implements OnInit {
  private readonly rota = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly avaliacoes = inject(AvaliacaoService);

  private submissaoId = '';

  readonly detalhe = signal<DetalheAvaliacao | null>(null);
  readonly comentario = signal('');

  readonly carregando = signal(true);
  readonly enviando = signal(false);
  readonly erro = signal<string | null>(null);

  readonly podePedirRevisao = computed(() => this.comentario().trim().length > 0);

  ngOnInit(): void {
    const submissaoId = this.rota.snapshot.paramMap.get('submissaoId');
    if (submissaoId === null) {
      this.router.navigate(['/professor/avaliacoes']);
      return;
    }
    this.submissaoId = submissaoId;
    this.carregar();
  }

  aprovar(): void {
    this.avaliar('APROVADO');
  }

  pedirRevisao(): void {
    if (!this.podePedirRevisao()) {
      this.erro.set('Escreva o que precisa ser corrigido antes de pedir revisão.');
      return;
    }
    this.avaliar('REVISAO_NECESSARIA');
  }

  voltar(): void {
    this.router.navigate(['/professor/avaliacoes']);
  }

  private avaliar(decisao: 'APROVADO' | 'REVISAO_NECESSARIA'): void {
    this.enviando.set(true);
    this.erro.set(null);

    this.avaliacoes.avaliar(this.submissaoId, decisao, this.comentario().trim()).subscribe({
      next: () => {
        this.enviando.set(false);
        this.router.navigate(['/professor/avaliacoes']);
      },
      error: (erro: unknown) => {
        this.enviando.set(false);
        this.erro.set(mensagemDeErro(erro));
      },
    });
  }

  private carregar(): void {
    this.carregando.set(true);
    this.erro.set(null);

    this.avaliacoes.obterDetalhe(this.submissaoId).subscribe({
      next: (detalhe) => {
        this.detalhe.set(detalhe);
        this.carregando.set(false);
      },
      error: () => {
        this.erro.set('Não foi possível carregar esta submissão.');
        this.carregando.set(false);
      },
    });
  }
}

function mensagemDeErro(erro: unknown): string {
  if (erro instanceof HttpErrorResponse && typeof erro.error?.detail === 'string') {
    return erro.error.detail;
  }
  return 'Não foi possível registrar o parecer. Tente novamente.';
}

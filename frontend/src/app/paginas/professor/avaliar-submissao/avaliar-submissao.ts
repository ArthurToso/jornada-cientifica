import { HttpErrorResponse } from '@angular/common/http';
import { ChangeDetectionStrategy, Component, OnInit, computed, inject, signal } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { DatePipe } from '@angular/common';

import { BadgeEstado } from '../../../compartilhado/badge-estado/badge-estado';
import { Botao } from '../../../compartilhado/botao/botao';
import { CampoTexto } from '../../../compartilhado/campo-texto/campo-texto';
import { Cartao } from '../../../compartilhado/cartao/cartao';
import { AvaliacaoService } from '../../../nucleo/avaliacao-service';
import { Decisao, DetalheAvaliacao } from '../../../nucleo/modelos';

/**
 * Parecer do professor sobre uma submissao. RF27, RF28.
 *
 * O comentario e obrigatorio para solicitar revisao (o aluno precisa saber o que
 * corrigir) e opcional para aprovar. A mesma regra e validada de novo no servidor;
 * a checagem daqui so evita a ida ate o backend e explica o motivo na hora.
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

  readonly temComentario = computed(() => this.comentario().trim().length > 0);

  /** Aprovar dispensa comentario; solicitar revisao, nao. */
  readonly podeSolicitarRevisao = computed(() => this.temComentario());

  readonly avaliavel = computed(() => this.detalhe()?.ehAVersaoMaisRecente ?? false);

  /** Tentativas anteriores: o historico sem a versao que esta sendo avaliada. */
  readonly tentativasAnteriores = computed(() => {
    const avaliacao = this.detalhe();
    if (avaliacao === null) {
      return [];
    }
    return avaliacao.historico.filter((submissao) => submissao.id !== avaliacao.submissaoId);
  });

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

  solicitarRevisao(): void {
    if (!this.podeSolicitarRevisao()) {
      this.erro.set('Escreva o que precisa ser corrigido antes de solicitar revisão.');
      return;
    }
    this.avaliar('REVISAO_NECESSARIA');
  }

  voltar(): void {
    this.router.navigate(['/professor/avaliacoes']);
  }

  private avaliar(decisao: Decisao): void {
    this.enviando.set(true);
    this.erro.set(null);

    this.avaliacoes.avaliar(this.submissaoId, decisao, this.comentario().trim()).subscribe({
      next: () => {
        this.enviando.set(false);
        // Volta para a fila. A fila recarrega em ngOnInit, entao o item recem
        // avaliado ja nao vem na lista — nao ha estado velho para limpar aqui.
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
  // O backend responde RFC 7807 (ProblemDetail): `detail` traz a mensagem de negocio,
  // por exemplo o 409 de quando o aluno reenviou durante a avaliacao.
  if (erro instanceof HttpErrorResponse && typeof erro.error?.detail === 'string') {
    return erro.error.detail;
  }
  return 'Não foi possível registrar o parecer. Tente novamente.';
}

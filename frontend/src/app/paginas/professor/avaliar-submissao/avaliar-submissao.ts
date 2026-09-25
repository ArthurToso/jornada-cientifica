import { HttpErrorResponse } from '@angular/common/http';
import { ChangeDetectionStrategy, Component, OnInit, computed, inject, signal } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { DatePipe } from '@angular/common';

import { BadgeEstado } from '../../../compartilhado/badge-estado/badge-estado';
import { Botao } from '../../../compartilhado/botao/botao';
import { CampoTexto } from '../../../compartilhado/campo-texto/campo-texto';
import { Cartao } from '../../../compartilhado/cartao/cartao';
import { ConversaEtapa } from '../../../compartilhado/conversa-etapa/conversa-etapa';
import { ProducaoSubmissao } from '../../../compartilhado/producao-submissao/producao-submissao';
import { AvaliacaoService } from '../../../nucleo/avaliacao-service';
import { Decisao, DetalheAvaliacao, SubmissaoNoHistorico } from '../../../nucleo/modelos';
import { Aviso } from '../../../compartilhado/aviso/aviso';
import { CabecalhoTela } from '../../../compartilhado/cabecalho-tela/cabecalho-tela';
import { AuthService } from '../../../nucleo/auth/auth-service';

/**
 * Parecer do professor sobre uma submissao. RF27, RF28.
 *
 * O comentario e obrigatorio para solicitar revisao (o aluno precisa saber o que
 * corrigir) e opcional para aprovar. A mesma regra e validada de novo no servidor;
 * a checagem daqui so evita a ida ate o backend e explica o motivo na hora.
 *
 * As tentativas anteriores aparecem como conversa em coluna unica, no mesmo
 * componente que o aluno ve, e nao mais numa lista comprimida na lateral: o
 * professor le a evolucao de cima para baixo e termina na versao que precisa
 * avaliar, logo acima do campo de parecer.
 */
@Component({
  selector: 'jc-avaliar-submissao',
  imports: [
    Cartao,
    Botao,
    CampoTexto,
    ConversaEtapa,
    BadgeEstado,
    DatePipe,
    ProducaoSubmissao,
    Aviso,
    CabecalhoTela,
  ],
  templateUrl: './avaliar-submissao.html',
  styleUrl: './avaliar-submissao.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class AvaliarSubmissao implements OnInit {
  private readonly rota = inject(ActivatedRoute);
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  private readonly avaliacoes = inject(AvaliacaoService);

  private submissaoId = '';

  /** Nome de quem esta logado, para as iniciais do avatar na conversa. */
  readonly nomeDoUsuario = computed(() => this.auth.usuario()?.nomeCompleto ?? null);

  readonly detalhe = signal<DetalheAvaliacao | null>(null);
  readonly comentario = signal('');

  readonly carregando = signal(true);
  readonly enviando = signal(false);
  readonly erro = signal<string | null>(null);

  readonly temComentario = computed(() => this.comentario().trim().length > 0);

  /** Aprovar dispensa comentario; solicitar revisao, nao. */
  readonly podeSolicitarRevisao = computed(() => this.temComentario());

  /**
   * Ja existe parecer nesta submissao. Acontece quando o professor chega aqui pela
   * aba "Ja avaliadas": a tela vira consulta, sem formulario. Feedback e imutavel
   * (regra 2) — trocar de ideia so pelo caminho do aluno reenviar.
   */
  readonly jaAvaliada = computed(() => {
    const avaliacao = this.detalhe();
    if (avaliacao === null) {
      return false;
    }
    return avaliacao.submissao.feedback !== null;
  });

  readonly parecerRegistrado = computed(() => this.detalhe()?.submissao.feedback ?? null);

  readonly avaliavel = computed(() => {
    const avaliacao = this.detalhe();
    if (avaliacao === null) {
      return false;
    }
    return avaliacao.ehAVersaoMaisRecente && !this.jaAvaliada();
  });

  /**
   * Tentativas anteriores: o historico sem a versao que esta sendo avaliada.
   * Vem do backend na ordem do mais recente para o mais antigo.
   */
  readonly tentativasAnteriores = computed(() => {
    const avaliacao = this.detalhe();
    if (avaliacao === null) {
      return [];
    }
    return avaliacao.historico.filter((submissao) => submissao.id !== avaliacao.submissaoId);
  });

  /**
   * As mesmas tentativas em ordem cronologica, que e como se le uma conversa:
   * a primeira entrega no topo e o ultimo parecer encostado na versao nova.
   */
  readonly conversaAnterior = computed(() => {
    const doMaisNovoAoMaisAntigo: SubmissaoNoHistorico[] = this.tentativasAnteriores();
    const cronologica: SubmissaoNoHistorico[] = [...doMaisNovoAoMaisAntigo];
    cronologica.reverse();
    return cronologica;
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

import { ChangeDetectionStrategy, Component, OnInit, computed, inject, signal } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';

import { Botao } from '../../../compartilhado/botao/botao';
import { ConversaEtapa } from '../../../compartilhado/conversa-etapa/conversa-etapa';
import { SubmissaoNoHistorico } from '../../../nucleo/modelos';
import { SubmissaoService } from '../../../nucleo/submissao-service';
import { Icone } from '../../../compartilhado/icone/icone';
import { Aviso } from '../../../compartilhado/aviso/aviso';
import { CabecalhoTela } from '../../../compartilhado/cabecalho-tela/cabecalho-tela';
import { AuthService } from '../../../nucleo/auth/auth-service';

/**
 * Todas as versões enviadas na etapa, com data, situação e o feedback recebido.
 *
 * A lista vem pronta do backend, da mais recente para a mais antiga, e ja marca
 * qual e a vigente (valorDoMomento). O frontend nao recalcula isso: a regra do
 * "valor do momento" mora num unico metodo de dominio no servidor (regra 4).
 *
 * O desenho da lista e o mesmo componente de conversa usado na tela de escrita.
 * Aqui a ordem e a do backend (mais recente primeiro), porque esta tela e
 * consulta de arquivo, e nao a conversa que o aluno esta continuando.
 */
@Component({
  selector: 'jc-historico-etapa',
  imports: [Botao, ConversaEtapa, Icone, Aviso, CabecalhoTela],
  templateUrl: './historico-etapa.html',
  styleUrl: './historico-etapa.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class HistoricoEtapa implements OnInit {
  private readonly rota = inject(ActivatedRoute);
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  private readonly submissoes = inject(SubmissaoService);

  private faseId = '';
  private etapaId = '';

  /** Nome de quem esta logado, para as iniciais do avatar na conversa. */
  readonly nomeDoUsuario = computed(() => this.auth.usuario()?.nomeCompleto ?? null);
  /** Para a foto de perfil no avatar da conversa (JC0064). */
  readonly idDoUsuario = computed(() => this.auth.usuario()?.id ?? null);

  readonly historico = signal<SubmissaoNoHistorico[]>([]);
  readonly carregando = signal(true);
  readonly erro = signal<string | null>(null);

  ngOnInit(): void {
    const faseId = this.rota.snapshot.paramMap.get('faseId');
    const etapaId = this.rota.snapshot.paramMap.get('etapaId');
    if (faseId === null || etapaId === null) {
      this.router.navigate(['/aluno/dashboard']);
      return;
    }
    this.faseId = faseId;
    this.etapaId = etapaId;
    this.carregar();
  }

  /** Link de voltar do topo: o resultado da etapa, o mesmo destino do botao de baixo. */
  destinoDoVoltar(): string[] {
    return ['/aluno/fases', this.faseId, 'etapas', this.etapaId, 'resultado'];
  }

  voltar(): void {
    this.router.navigate(['/aluno/fases', this.faseId, 'etapas', this.etapaId, 'resultado']);
  }

  private carregar(): void {
    this.carregando.set(true);
    this.erro.set(null);

    this.submissoes.listarHistorico(this.etapaId).subscribe({
      next: (historico) => {
        this.historico.set(historico);
        this.carregando.set(false);
      },
      error: () => {
        this.erro.set('Não foi possível carregar o histórico desta etapa.');
        this.carregando.set(false);
      },
    });
  }
}

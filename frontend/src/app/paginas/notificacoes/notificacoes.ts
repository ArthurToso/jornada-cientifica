import { ChangeDetectionStrategy, Component, OnInit, inject, signal } from '@angular/core';
import { Router } from '@angular/router';

import { Aviso } from '../../compartilhado/aviso/aviso';
import { Botao } from '../../compartilhado/botao/botao';
import { CabecalhoTela } from '../../compartilhado/cabecalho-tela/cabecalho-tela';
import { Cartao } from '../../compartilhado/cartao/cartao';
import { Vazio } from '../../compartilhado/vazio/vazio';
import { tempoDecorrido } from '../../compartilhado/tempo-decorrido';
import { Notificacao } from '../../nucleo/modelos';
import { NotificacaoService } from '../../nucleo/notificacao-service';

/** Quantas notificacoes cada "Carregar mais" traz. */
const TAMANHO_DA_PAGINA = 20;

/**
 * Todas as notificacoes do usuario, mais recentes primeiro. RF79.
 *
 * A mesma tela atende aluno e professor, como Configuracoes: esta pendurada em
 * /aluno/notificacoes e /professor/notificacoes, e o guard de papel continua morando na
 * rota-mae de cada um.
 *
 * "Carregar mais" acrescenta a pagina seguinte no fim da lista, em vez de trocar de
 * pagina: quem rola uma lista de avisos quer continuar de onde parou.
 */
@Component({
  selector: 'jc-notificacoes',
  imports: [Aviso, Botao, CabecalhoTela, Cartao, Vazio],
  templateUrl: './notificacoes.html',
  styleUrl: './notificacoes.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class Notificacoes implements OnInit {
  private readonly notificacoes = inject(NotificacaoService);
  private readonly router = inject(Router);

  readonly itens = signal<Notificacao[]>([]);
  readonly total = signal(0);
  readonly carregando = signal(true);
  readonly carregandoMais = signal(false);
  readonly erro = signal<string | null>(null);

  readonly naoLidas = this.notificacoes.naoLidas;
  readonly tempoDecorrido = tempoDecorrido;

  private proximaPagina = 0;

  ngOnInit(): void {
    this.carregarPagina();
  }

  temMais(): boolean {
    return this.itens().length < this.total();
  }

  carregarMais(): void {
    if (this.carregandoMais() || !this.temMais()) {
      return;
    }
    this.carregandoMais.set(true);
    this.carregarPagina();
  }

  abrir(notificacao: Notificacao): void {
    if (notificacao.lida) {
      this.router.navigateByUrl(notificacao.link);
      return;
    }
    // Navega mesmo se marcar falhar: ir ate o aviso e o que a pessoa pediu.
    this.notificacoes.marcarComoLida(notificacao.id).subscribe({
      next: () => this.router.navigateByUrl(notificacao.link),
      error: () => this.router.navigateByUrl(notificacao.link),
    });
  }

  marcarTodas(): void {
    this.notificacoes.marcarTodasComoLidas().subscribe(() => {
      const lidas: Notificacao[] = [];
      for (const notificacao of this.itens()) {
        lidas.push({ ...notificacao, lida: true });
      }
      this.itens.set(lidas);
    });
  }

  private carregarPagina(): void {
    this.notificacoes.listar(this.proximaPagina, TAMANHO_DA_PAGINA).subscribe({
      next: (pagina) => {
        this.itens.set([...this.itens(), ...pagina.itens]);
        this.total.set(pagina.total);
        this.proximaPagina = pagina.pagina + 1;
        this.carregando.set(false);
        this.carregandoMais.set(false);
      },
      error: () => {
        this.erro.set('Não foi possível carregar as notificações. Tente de novo em instantes.');
        this.carregando.set(false);
        this.carregandoMais.set(false);
      },
    });
  }
}

import { ChangeDetectionStrategy, Component, computed, inject, input } from '@angular/core';
import { RouterLink } from '@angular/router';

import { AuthService } from '../../nucleo/auth/auth-service';
import { GamificacaoService } from '../../nucleo/gamificacao-service';
import { Icone } from '../icone/icone';
import { SeletorTema } from '../seletor-tema/seletor-tema';
import { Sino } from '../sino/sino';

/**
 * Topo de toda tela autenticada (design.md secao 6), medidas do canvas.
 *
 * A esquerda: link de voltar, rotulo em caixa alta, H1 e subtitulo. A direita: a pilula
 * de XP (so para o aluno), o seletor de tema, o sino (aluno e professor) e as acoes da
 * tela (slot `acoes`).
 *
 * Mora na pagina, e nao no shell, porque metade dos titulos e dinamica (nome da fase,
 * da etapa, do aluno) e so a pagina os conhece. O XP e lido do mesmo signal que o menu
 * usa (GamificacaoService), entao os dois nunca mostram numeros diferentes.
 *
 * O voltar e um <a routerLink>, e nao um botao que chama router.navigate: e navegacao,
 * entao abre em outra aba com o botao do meio e o leitor de tela anuncia "link".
 */
@Component({
  selector: 'jc-cabecalho-tela',
  imports: [RouterLink, Icone, SeletorTema, Sino],
  templateUrl: './cabecalho-tela.html',
  styleUrl: './cabecalho-tela.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class CabecalhoTela {
  private readonly auth = inject(AuthService);
  private readonly gamificacao = inject(GamificacaoService);

  readonly titulo = input.required<string>();
  readonly subtitulo = input<string | null>(null);
  readonly rotulo = input<string | null>(null);
  /** Destino do voltar, no formato do routerLink (['/aluno/fases', id]). */
  readonly voltarPara = input<string | unknown[] | null>(null);
  readonly voltarRotulo = input<string | null>(null);
  /** Titulo de 44px, so no dashboard; as outras telas usam 38px. */
  readonly grande = input(false);

  readonly ehAluno = computed(() => this.auth.papel() === 'ALUNO');
  readonly xpTotal = computed(() => this.gamificacao.conquistas()?.xpTotal ?? null);
}

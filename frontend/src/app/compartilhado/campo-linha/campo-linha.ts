import { ChangeDetectionStrategy, Component, input, model } from '@angular/core';

import { Icone, NomeIcone } from '../icone/icone';

/**
 * Campo de uma linha (design.md secao 8): rotulo acima, icone a esquerda opcional,
 * caixa de 48px. Usado no login, no cadastro e nas turmas.
 *
 * O valor usa `model()`, como jc-campo-texto e jc-campo-senha: quem usa escreve
 * `[(valor)]="email"` com um signal e recebe cada digitacao.
 *
 * `idCampo` e obrigatorio pelo mesmo motivo do jc-campo-senha: com varios campos na
 * mesma tela, um id fixo aqui dentro faria todo `for` de rotulo apontar para o primeiro.
 *
 * O conteudo projetado (<ng-content />) entra ao lado da caixa, na mesma linha — e onde
 * a tela de turmas poe o botao "Matricular" junto do e-mail.
 */
@Component({
  selector: 'jc-campo-linha',
  imports: [Icone],
  templateUrl: './campo-linha.html',
  styleUrl: './campo-linha.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class CampoLinha {
  readonly valor = model.required<string>();

  readonly idCampo = input.required<string>();
  readonly rotulo = input.required<string>();
  readonly icone = input<NomeIcone | null>(null);
  readonly tipo = input<'text' | 'email'>('text');
  readonly nome = input('');
  readonly placeholder = input('');
  readonly autocomplete = input('off');
  /** Texto de apoio entre o rotulo e a caixa ("Unico no sistema inteiro."). */
  readonly ajuda = input<string | null>(null);
  readonly tamanhoMaximo = input<number | null>(null);
  readonly desabilitado = input(false);

  aoDigitar(evento: Event): void {
    const campo = evento.target as HTMLInputElement;
    this.valor.set(campo.value);
  }
}

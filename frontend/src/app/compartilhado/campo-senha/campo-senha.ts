import { ChangeDetectionStrategy, Component, computed, input, model, signal } from '@angular/core';

import { Icone } from '../icone/icone';

/**
 * Campo de senha com o olho de mostrar/ocultar. RF59, e tambem o cadastro publico.
 *
 * O valor usa `model()`, o signal de mao dupla do Angular: quem usa o componente
 * escreve `[(valor)]="senha"` e recebe cada digitacao. Mesmo padrao de `campo-texto`.
 *
 * `idCampo` e obrigatorio porque a tela de configuracoes desenha TRES destes na mesma
 * pagina: um id fixo aqui dentro repetiria o mesmo id tres vezes, e o `for` do rotulo
 * apontaria sempre para o primeiro campo.
 *
 * O olho nao e enfeite de acessibilidade: ele troca o `type` do input entre `password` e
 * `text`. Com `type="text"` o gerenciador de senhas do navegador deixa de tratar o campo
 * como senha enquanto estiver visivel — e por isso que `autocomplete` continua sendo
 * declarado por quem usa o componente.
 */
@Component({
  selector: 'jc-campo-senha',
  imports: [Icone],
  templateUrl: './campo-senha.html',
  styleUrl: './campo-senha.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class CampoSenha {
  readonly valor = model.required<string>();

  readonly idCampo = input.required<string>();
  readonly rotulo = input.required<string>();
  readonly nome = input('senha');
  readonly placeholder = input('');
  readonly autocomplete = input('current-password');
  readonly desabilitado = input(false);

  readonly visivel = signal(false);

  /*
   * O tipo do input sai daqui, e nao de um `?:` no template, porque a regra de estilo
   * do projeto pede expressao simples no HTML.
   */
  readonly tipo = computed<'text' | 'password'>(() => {
    if (this.visivel()) {
      return 'text';
    }
    return 'password';
  });

  readonly rotuloDoOlho = computed<string>(() => {
    if (this.visivel()) {
      return 'Ocultar senha';
    }
    return 'Mostrar senha';
  });

  alternarVisibilidade(): void {
    this.visivel.set(!this.visivel());
  }

  aoDigitar(evento: Event): void {
    const campo = evento.target as HTMLInputElement;
    this.valor.set(campo.value);
  }
}

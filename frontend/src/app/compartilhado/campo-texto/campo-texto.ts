import { ChangeDetectionStrategy, Component, computed, input, model } from '@angular/core';

/**
 * Campo de texto multilinha com contador de caracteres (RF21).
 *
 * O valor usa `model()`, o signal de mao dupla do Angular: quem usa o componente
 * escreve `[(valor)]="titulo"` e o pai recebe cada digitacao. E o substituto
 * moderno do par @Input/@Output com sufixo Change.
 *
 * Os limites vem da configuracao da etapa em banco — nunca fixados aqui. Campo,
 * contador e limite sao o mesmo requisito (RF21).
 */
@Component({
  selector: 'jc-campo-texto',
  templateUrl: './campo-texto.html',
  styleUrl: './campo-texto.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class CampoTexto {
  readonly valor = model.required<string>();

  /**
   * O id do textarea, ligado ao rotulo pelo `for`. Tem valor padrao para as telas que
   * usam um campo so; a tela com varios campos (dicas das etapas, JC0134) passa um id
   * por campo, senao todos os rotulos apontariam para o primeiro textarea.
   */
  readonly idCampo = input('campo-texto');

  readonly rotulo = input<string | null>(null);
  readonly placeholder = input('');
  readonly linhas = input(3);
  readonly minimo = input<number | null>(null);
  readonly maximo = input<number | null>(null);
  readonly desabilitado = input(false);
  /**
   * Texto longo que alguem vai ler com atencao (parecer, orientacao): o campo vira
   * folha (design.md secao 7). Campo curto, como o titulo da Fase 1, fica sem.
   */
  readonly folha = input(false);

  readonly quantidade = computed(() => this.valor().trim().length);

  readonly curtoDemais = computed(() => {
    const minimo = this.minimo();
    return minimo !== null && this.quantidade() > 0 && this.quantidade() < minimo;
  });

  readonly longoDemais = computed(() => {
    const maximo = this.maximo();
    return maximo !== null && this.quantidade() > maximo;
  });

  readonly foraDoLimite = computed(() => this.curtoDemais() || this.longoDemais());

  readonly textoDoContador = computed(() => {
    const maximo = this.maximo();
    if (maximo === null) {
      return `${this.quantidade()} caracteres`;
    }
    return `${this.quantidade()}/${maximo}`;
  });

  readonly mensagemDeLimite = computed(() => {
    if (this.curtoDemais()) {
      return `Mínimo de ${this.minimo()} caracteres.`;
    }
    if (this.longoDemais()) {
      return `Máximo de ${this.maximo()} caracteres.`;
    }
    return null;
  });

  aoDigitar(evento: Event): void {
    const campo = evento.target as HTMLTextAreaElement;
    this.valor.set(campo.value);
  }
}

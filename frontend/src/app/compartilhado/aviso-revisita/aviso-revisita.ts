import { ChangeDetectionStrategy, Component, inject } from '@angular/core';
import { Router } from '@angular/router';

import { Botao } from '../botao/botao';
import { Icone } from '../icone/icone';
import { Aviso } from '../aviso/aviso';

/**
 * Faixa que avisa o aluno de que ele esta revisitando uma fase ja concluida (RF49).
 *
 * Quem decide se a faixa aparece e a tela que a usa, com faseEstaConcluida — este
 * componente nao consulta estado nenhum. "Voltar a jornada" leva ao dashboard, que
 * recarrega a trilha ao abrir: a fase ativa aparece como o backend a calcula, sem a
 * tela precisar lembrar de onde o aluno veio.
 */
@Component({
  selector: 'jc-aviso-revisita',
  imports: [Botao, Icone, Aviso],
  templateUrl: './aviso-revisita.html',
  styleUrl: './aviso-revisita.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class AvisoRevisita {
  private readonly router = inject(Router);

  voltarAJornada(): void {
    this.router.navigate(['/aluno/dashboard']);
  }
}

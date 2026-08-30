import { ChangeDetectionStrategy, Component, OnInit, computed, inject, signal } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';

import { BadgeEstado } from '../../../compartilhado/badge-estado/badge-estado';
import { Botao } from '../../../compartilhado/botao/botao';
import { Cartao } from '../../../compartilhado/cartao/cartao';
import { Stepper } from '../../../compartilhado/stepper/stepper';
import { ArquivoService } from '../../../nucleo/arquivo-service';
import { JornadaService } from '../../../nucleo/jornada-service';
import { DetalheFase, EtapaNaFase } from '../../../nucleo/modelos';
import { passosDaFase1 } from '../passos-da-fase';

/**
 * Abertura da fase: orientacao publicada pelo professor (com anexo), descricao,
 * tempo estimado, recompensa e o ponto onde a missao interativa vai entrar.
 * RF13, RF15.
 */
@Component({
  selector: 'jc-fase-introducao',
  imports: [Cartao, Botao, Stepper, BadgeEstado],
  templateUrl: './fase-introducao.html',
  styleUrl: './fase-introducao.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class FaseIntroducao implements OnInit {
  private readonly rota = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly jornada = inject(JornadaService);
  private readonly arquivos = inject(ArquivoService);

  readonly fase = signal<DetalheFase | null>(null);
  readonly carregando = signal(true);
  readonly erro = signal<string | null>(null);
  readonly baixandoAnexo = signal(false);

  /** A Fase 1 tem uma etapa so ("Título do Artigo"); e ela que guia o stepper. */
  readonly etapaPrincipal = computed<EtapaNaFase | null>(() => this.fase()?.etapas[0] ?? null);

  readonly passos = computed(() => passosDaFase1(this.etapaPrincipal()?.estado ?? 'NAO_INICIADA'));

  ngOnInit(): void {
    const faseId = this.rota.snapshot.paramMap.get('faseId');
    if (faseId === null) {
      this.router.navigate(['/aluno/dashboard']);
      return;
    }
    this.carregar(faseId);
  }

  baixarAnexo(): void {
    const anexo = this.fase()?.anexo;
    if (anexo === null || anexo === undefined) {
      return;
    }
    this.baixandoAnexo.set(true);
    this.arquivos.baixar(anexo.id, anexo.nomeOriginal).subscribe({
      next: () => this.baixandoAnexo.set(false),
      error: () => {
        this.baixandoAnexo.set(false);
        this.erro.set('Não foi possível baixar o anexo da orientação.');
      },
    });
  }

  /** Leva para a tarefa de escrita, ou para o resultado se ja houver envio. */
  irParaEtapa(): void {
    const fase = this.fase();
    const etapa = this.etapaPrincipal();
    if (fase === null || etapa === null) {
      return;
    }

    const jaFoiEnviada = etapa.estado === 'EM_ANALISE' || etapa.estado === 'APROVADA';
    const destino = jaFoiEnviada ? 'resultado' : 'escrita';
    this.router.navigate(['/aluno/fases', fase.id, 'etapas', etapa.id, destino]);
  }

  rotuloDaAcao(): string {
    const estado = this.etapaPrincipal()?.estado ?? 'NAO_INICIADA';
    if (estado === 'EM_ANALISE') {
      return 'Ver situação da entrega';
    }
    if (estado === 'APROVADA') {
      return 'Ver feedback do professor';
    }
    if (estado === 'REVISAO_NECESSARIA') {
      return 'Enviar nova versão';
    }
    return 'Escrever o título';
  }

  tamanhoLegivel(bytes: number): string {
    const kilobytes = bytes / 1024;
    if (kilobytes < 1024) {
      return `${kilobytes.toFixed(0)} KB`;
    }
    return `${(kilobytes / 1024).toFixed(1)} MB`;
  }

  private carregar(faseId: string): void {
    this.carregando.set(true);
    this.erro.set(null);

    this.jornada.obterDetalheDaFase(faseId).subscribe({
      next: (fase) => {
        this.fase.set(fase);
        this.carregando.set(false);
      },
      error: () => {
        this.erro.set('Não foi possível carregar esta fase.');
        this.carregando.set(false);
      },
    });
  }
}

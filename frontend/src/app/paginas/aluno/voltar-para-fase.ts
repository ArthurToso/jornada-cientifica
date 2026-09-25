import { DetalheFase } from '../../nucleo/modelos';

/**
 * Texto do link de voltar das telas de dentro de uma fase (missao, escrita, envio de
 * arquivos, resultado): "Fase 2 · Especialista em Introducao...", como no canvas.
 * Num lugar so para as quatro telas escreverem o mesmo.
 */
export function rotuloVoltarParaFase(fase: DetalheFase): string {
  return `Fase ${fase.ordem} · ${fase.nome}`;
}

/** Destino do mesmo link: a introducao da fase. Formato do routerLink. */
export function destinoVoltarParaFase(faseId: string): string[] {
  return ['/aluno/fases', faseId];
}

import { PassoStepper } from '../../compartilhado/stepper/stepper';
import { DetalheFase, EstadoEtapa, EtapaNaFase } from '../../nucleo/modelos';

/**
 * Os tres passos de uma etapa, derivados do estado que veio do backend. Toda fase
 * tem a mesma forma — jogar a missao, produzir, receber o parecer — e o que muda
 * de uma para outra e so o nome do passo do meio.
 *
 * Fica fora dos componentes porque as tres telas da fase (introducao, producao e
 * resultado) desenham o mesmo stepper — se cada uma calculasse do seu jeito, elas
 * discordariam entre si na hora da demonstracao.
 */
export function passosDaEtapa(rotuloDaProducao: string, estado: EstadoEtapa): PassoStepper[] {
  return [
    { rotulo: 'Jogar Missão', estado: estado === 'NAO_INICIADA' ? 'ATUAL' : 'CONCLUIDO' },
    { rotulo: rotuloDaProducao, estado: passoDeEscrita(estado) },
    { rotulo: 'Receber Feedback', estado: passoDeFeedback(estado) },
  ];
}

/**
 * O nome do passo do meio, montado a partir da etapa — nunca fixado na tela.
 * Antes existia um rotulo por fase ("Escrever Título", "Enviar Artigos"); com varias
 * producoes por fase (RF25) isso viraria uma funcao nova a cada etapa cadastrada, e
 * qualquer etapa nova nasceria com o rotulo da errada.
 */
export function rotuloDaProducao(etapa: EtapaNaFase | null): string {
  if (etapa === null) {
    return 'Produzir';
  }
  if (etapa.tipoProducao === 'ARQUIVOS') {
    return `Enviar ${etapa.nome}`;
  }
  return `Escrever ${etapa.nome}`;
}

function passoDeEscrita(estado: EstadoEtapa): PassoStepper['estado'] {
  if (estado === 'NAO_INICIADA') {
    return 'PENDENTE';
  }
  if (estado === 'EM_ANDAMENTO' || estado === 'REVISAO_NECESSARIA') {
    return 'ATUAL';
  }
  return 'CONCLUIDO';
}

function passoDeFeedback(estado: EstadoEtapa): PassoStepper['estado'] {
  if (estado === 'EM_ANALISE') {
    return 'ATUAL';
  }
  if (estado === 'APROVADA') {
    return 'CONCLUIDO';
  }
  return 'PENDENTE';
}

/** Tela correspondente a cada passo da fase. */
export type DestinoDaFase = 'missao' | 'escrita' | 'arquivos' | 'resultado';

/**
 * Em que tela o aluno produz, conforme o formato que a etapa pede. Uma funcao so,
 * porque a introducao e o dashboard precisam concordar sobre isso — mandar o aluno
 * de uma etapa de PDFs para a tela de escrita mostraria um campo de texto que o
 * servidor vai recusar.
 */
export function telaDeProducao(etapa: EtapaNaFase): 'escrita' | 'arquivos' {
  if (etapa.tipoProducao === 'ARQUIVOS') {
    return 'arquivos';
  }
  return 'escrita';
}

/**
 * Para onde o botao de acao da introducao leva o aluno, dado o estado da etapa em que
 * ele esta.
 *
 * Mora ao lado de passosDaEtapa porque as duas funcoes precisam concordar: o destino
 * tem de ser a tela do passo que o stepper marca como ATUAL. Quando essa decisao
 * estava solta dentro do componente, o stepper apontava "Jogar Missao" e o botao
 * pulava direto para a escrita.
 */
export function destinoDaEtapa(estado: EstadoEtapa): DestinoDaFase {
  if (estado === 'NAO_INICIADA') {
    return 'missao';
  }
  if (estado === 'EM_ANDAMENTO' || estado === 'REVISAO_NECESSARIA') {
    return 'escrita';
  }
  return 'resultado';
}

/**
 * A etapa em que o aluno esta agora dentro da fase (RF25).
 *
 * Quem decide e o backend, em etapaAtualId — a tela nao refaz a conta, senao a regra
 * de sequencia passaria a existir em dois lugares e eles divergiriam. Os desvios aqui
 * sao so para nao quebrar a tela:
 *
 *   etapaAtualId nulo  -> todas aprovadas: a ultima etapa e a que o aluno revisita
 *   id desconhecido    -> resposta velha em cache: cai na primeira etapa
 */
export function etapaAtualDaFase(fase: DetalheFase | null): EtapaNaFase | null {
  if (fase === null || fase.etapas.length === 0) {
    return null;
  }
  if (fase.etapaAtualId === null) {
    return fase.etapas[fase.etapas.length - 1];
  }
  const atual = fase.etapas.find((etapa) => etapa.id === fase.etapaAtualId);
  if (atual === undefined) {
    return fase.etapas[0];
  }
  return atual;
}

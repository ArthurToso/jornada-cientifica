import { PassoStepper } from '../../compartilhado/stepper/stepper';
import { EstadoEtapa } from '../../nucleo/modelos';

/**
 * Os tres passos da Fase 1, derivados do estado da etapa que veio do backend.
 *
 * Fica fora dos componentes porque as tres telas da fase (introducao, escrita e
 * resultado) desenham o mesmo stepper — se cada uma calculasse do seu jeito, elas
 * discordariam entre si na hora da demonstracao.
 */
export function passosDaFase1(estado: EstadoEtapa): PassoStepper[] {
  return [
    { rotulo: 'Jogar Missão', estado: estado === 'NAO_INICIADA' ? 'ATUAL' : 'CONCLUIDO' },
    { rotulo: 'Escrever Título', estado: passoDeEscrita(estado) },
    { rotulo: 'Receber Feedback', estado: passoDeFeedback(estado) },
  ];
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
export type DestinoDaFase = 'missao' | 'escrita' | 'resultado';

/**
 * Para onde o botao de acao da introducao leva o aluno.
 *
 * Mora ao lado de passosDaFase1 porque as duas funcoes precisam concordar: o
 * destino tem de ser a tela do passo que o stepper marca como ATUAL. Quando essa
 * decisao estava solta dentro do componente, o stepper apontava "Jogar Missao" e
 * o botao pulava direto para a escrita.
 */
export function destinoDaFase1(estado: EstadoEtapa): DestinoDaFase {
  if (estado === 'NAO_INICIADA') {
    return 'missao';
  }
  if (estado === 'EM_ANDAMENTO' || estado === 'REVISAO_NECESSARIA') {
    return 'escrita';
  }
  return 'resultado';
}

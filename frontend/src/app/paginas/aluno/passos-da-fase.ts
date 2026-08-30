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
